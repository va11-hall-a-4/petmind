package com.petmind.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.petmind.vo.RecognitionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecognitionService {

    private static final int LOW_CONFIDENCE_THRESHOLD = 70;
    private static final String DEFAULT_IMAGE_MIME_TYPE = "image/jpeg";
    private static final Pattern BREED_JSON_PATTERN = Pattern.compile("\"breed\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern BREED_TEXT_PATTERN = Pattern.compile("品种\\s*[:：]\\s*([^，。,\\n]+)");
    private static final Pattern CONFIDENCE_PATTERN = Pattern.compile("(?:confidence|置信度)\\s*[:：]?\\s*(\\d{1,3})");

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${petmind.volcengine.vision.model-id}")
    private String visionModelId;

    @Value("${petmind.volcengine.vision.api-key}")
    private String visionApiKey;

    @Value("${petmind.volcengine.vision.endpoint}")
    private String visionEndpoint;

    /**
     * 宠物品种识别 - 火山方舟视觉理解模型
     * 流程：上传图片→转Base64→调用模型→解析品种和置信度
     */
    public RecognitionResult recognizePet(MultipartFile image) {
        validateVisionConfig();

        String base64Image;
        try {
            base64Image = Base64.getEncoder().encodeToString(image.getBytes());
        } catch (Exception e) {
            log.error("图片转Base64失败", e);
            throw new RuntimeException("图片处理失败");
        }

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", visionModelId);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode message = objectMapper.createObjectNode();
        message.put("role", "user");

        ArrayNode content = objectMapper.createArrayNode();

        ObjectNode textPart = objectMapper.createObjectNode();
        textPart.put("type", "text");
        textPart.put(
            "text",
            "请识别这张图片中的宠物品种。只返回 JSON，不要 Markdown，不要额外解释。"
                + "格式为 {\"breed\":\"品种名称\",\"confidence\":0-100,\"description\":\"50字内简短描述\"}。"
                + "如果无法判断，也必须返回 JSON，并将 breed 设为“未知品种”。"
        );
        content.add(textPart);

        ObjectNode imagePart = objectMapper.createObjectNode();
        imagePart.put("type", "image_url");
        ObjectNode imageUrl = objectMapper.createObjectNode();
        String mimeType = image.getContentType();
        if (mimeType == null || mimeType.isBlank()) {
            mimeType = DEFAULT_IMAGE_MIME_TYPE;
        }
        imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
        imagePart.set("image_url", imageUrl);
        content.add(imagePart);

        message.set("content", content);
        messages.add(message);

        requestBody.set("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(visionApiKey);

        HttpEntity<String> entity;
        try {
            entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);
        } catch (Exception e) {
            throw new RuntimeException("请求序列化失败", e);
        }

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                visionEndpoint, HttpMethod.POST, entity, String.class
            );

            return parseVisionResponse(response.getBody());
        } catch (RestClientResponseException e) {
            log.error(
                "识图服务调用失败, status={}, body={}",
                e.getStatusCode(),
                abbreviate(e.getResponseBodyAsString(), 500)
            );
            throw new RuntimeException("识图服务调用失败: " + abbreviate(e.getResponseBodyAsString(), 120), e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("识图调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("识图服务调用失败", e);
        }
    }

    /**
     * 解析视觉模型响应
     * 火山方舟返回格式与OpenAI兼容
     */
    private RecognitionResult parseVisionResponse(String responseBody) {
        try {
            if (responseBody == null || responseBody.isBlank()) {
                throw new RuntimeException("识图服务返回空响应");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new RuntimeException("识图服务返回格式异常");
            }

            String content = extractMessageContent(choices.get(0).path("message").path("content"));
            if (content == null || content.isBlank()) {
                throw new RuntimeException("识图服务未返回有效内容");
            }

            log.debug("识图模型原始返回: {}", content);

            JsonNode resultJson;
            try {
                String cleanContent = stripMarkdownCodeFence(content);
                resultJson = objectMapper.readTree(cleanContent);
            } catch (Exception e) {
                log.warn("识图返回非JSON，尝试文本提取: {}", content);
                return extractFromText(content);
            }

            String breed = normalizeBreed(resultJson.path("breed").asText());
            int confidence = normalizeConfidence(resultJson.path("confidence").asInt(0));
            String description = abbreviate(resultJson.path("description").asText(""), 120);
            return buildRecognitionResult(breed, confidence, description);
        } catch (Exception e) {
            log.error("解析识图响应失败: {}", e.getMessage(), e);
            throw new RuntimeException("识图结果解析失败", e);
        }
    }

    /**
     * 从文本提取（降级方案）
     */
    private RecognitionResult extractFromText(String text) {
        String safeText = text == null ? "" : text.trim();
        String breed = extractPattern(safeText, BREED_JSON_PATTERN);
        if (breed == null) {
            breed = extractPattern(safeText, BREED_TEXT_PATTERN);
        }
        if (breed == null) {
            breed = "未知品种";
        }

        Integer extractedConfidence = extractIntegerPattern(safeText, CONFIDENCE_PATTERN);
        int confidence = extractedConfidence == null ? 0 : normalizeConfidence(extractedConfidence);

        if (safeText.contains("金毛") || safeText.contains("Golden")) {
            breed = "金毛寻回犬";
        } else if (safeText.contains("拉布拉多") || safeText.contains("Labrador")) {
            breed = "拉布拉多";
        } else if (safeText.contains("布偶") || safeText.contains("Ragdoll")) {
            breed = "布偶猫";
        }

        return buildRecognitionResult(
            normalizeBreed(breed),
            confidence,
            abbreviate(safeText, 120)
        );
    }

    private String guessSpecies(String breed) {
        if (breed == null || breed.isBlank()) {
            return "other";
        }
        if (breed.contains("猫") || breed.contains("Cat")) return "cat";
        if (breed.contains("狗") || breed.contains("Dog") || breed.contains("犬")) return "dog";
        return "other";
    }

    private void validateVisionConfig() {
        if (visionModelId == null || visionModelId.isBlank()) {
            throw new RuntimeException("未配置视觉识别模型");
        }
        if (visionApiKey == null || visionApiKey.isBlank()) {
            throw new RuntimeException("未配置视觉识别 API Key");
        }
        if (visionEndpoint == null || visionEndpoint.isBlank()) {
            throw new RuntimeException("未配置视觉识别服务地址");
        }
    }

    private RecognitionResult buildRecognitionResult(String breed, int confidence, String description) {
        String normalizedBreed = normalizeBreed(breed);
        int normalizedConfidence = normalizeConfidence(confidence);
        return RecognitionResult.builder()
            .breed(normalizedBreed)
            .confidence(normalizedConfidence)
            .description(description == null || description.isBlank() ? "模型未返回描述" : description)
            .species(guessSpecies(normalizedBreed))
            .isLowConfidence(normalizedConfidence < LOW_CONFIDENCE_THRESHOLD)
            .build();
    }

    private String normalizeBreed(String breed) {
        if (breed == null || breed.isBlank()) {
            return "未知品种";
        }
        return breed.trim();
    }

    private int normalizeConfidence(int confidence) {
        if (confidence < 0) {
            return 0;
        }
        return Math.min(confidence, 100);
    }

    private String stripMarkdownCodeFence(String content) {
        return content.replaceAll("```json\\s*", "")
            .replaceAll("```\\s*", "")
            .trim();
    }

    private String extractMessageContent(JsonNode contentNode) {
        if (contentNode == null || contentNode.isMissingNode() || contentNode.isNull()) {
            return "";
        }
        if (contentNode.isTextual()) {
            return contentNode.asText();
        }
        if (contentNode.isArray()) {
            StringBuilder builder = new StringBuilder();
            for (JsonNode item : contentNode) {
                if (item.path("type").asText().equals("text")) {
                    if (builder.length() > 0) {
                        builder.append('\n');
                    }
                    builder.append(item.path("text").asText());
                }
            }
            return builder.toString();
        }
        return contentNode.toString();
    }

    private String extractPattern(String text, Pattern pattern) {
        if (text == null || text.isBlank()) {
            return null;
        }
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private Integer extractIntegerPattern(String text, Pattern pattern) {
        String value = extractPattern(text, pattern);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String abbreviate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLength - 3)) + "...";
    }
}
