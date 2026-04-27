package com.petmind.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.petmind.entity.ChatMessage;
import com.petmind.entity.ChatSession;
import com.petmind.vo.MedicalReply;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ChatSessionService sessionService;

    @Value("${petmind.volcengine.medical.model-id}")
    private String medicalModelId;

    @Value("${petmind.volcengine.medical.api-key}")
    private String medicalApiKey;

    @Value("${petmind.volcengine.medical.endpoint}")
    private String medicalEndpoint;

    /**
     * 宠物问诊 - 火山方舟对话模型
     * 支持双模式：medical（问诊）/ casual（闲聊）
     */
    public MedicalReply processChat(String content, String mode, Long sessionId, Long userId) {
        // 1. 获取或创建会话
        ChatSession session = sessionService.getOrCreateSession(sessionId, userId, mode);
        
        // 2. 获取历史消息（最近10条）
        List<ChatMessage> history = sessionService.getRecentMessages(session.getId(), userId, 10);

        MedicalReply reply;
        try {
            // 3. 构建请求
            ObjectNode requestBody = buildRequest(content, mode, history);

            // 4. 调用API
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(medicalApiKey);
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(requestBody), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                medicalEndpoint,
                HttpMethod.POST,
                entity,
                String.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("问诊API错误: {}", response.getBody());
                throw new RuntimeException("问诊服务异常");
            }

            // 5. 解析响应
            reply = parseMedicalResponse(response.getBody(), mode);
        } catch (Exception e) {
            log.error("问诊API调用失败, sessionId={}, mode={}", session.getId(), mode, e);
            reply = getMockMedicalReply(mode);
        }

        try {
            sessionService.saveMessage(session.getId(), userId, "user", content, null);
            sessionService.saveMessage(
                session.getId(),
                userId,
                "assistant",
                getPersistedAssistantContent(reply),
                reply.getMedicalMeta()
            );
        } catch (Exception e) {
            log.error("问诊消息落库失败, sessionId={}, mode={}", session.getId(), mode, e);
        }

        return reply;
    }

    /**
     * 流式问诊 - SSE输出
     */
    public SseEmitter streamChat(String content, String mode, Long sessionId, Long userId) {
        SseEmitter emitter = new SseEmitter(60000L); // 60秒超时
        
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                ChatSession session = sessionService.getOrCreateSession(sessionId, userId, mode);
                // 构建流式请求
                ObjectNode requestBody = buildRequest(content, mode, 
                    sessionService.getRecentMessages(session.getId(), userId, 10));
                requestBody.put("stream", true); // 关键：开启流式

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(medicalApiKey);
                headers.setAccept(List.of(MediaType.TEXT_EVENT_STREAM));

                // 使用WebClient或RestTemplate的流式支持
                // 这里简化示例，实际需用WebClient
                processStream(emitter, requestBody, headers);
                
            } catch (Exception e) {
                log.error("流式输出失败", e);
                emitter.completeWithError(e);
            }
        });
        
        return emitter;
    }

    /**
     * 构建请求体
     */
    private ObjectNode buildRequest(String content, String mode, List<ChatMessage> history) {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", medicalModelId);
        
        // 温度设置：问诊严谨(0.3)，闲聊活泼(0.7)
        requestBody.put("temperature", "medical".equals(mode) ? 0.3 : 0.7);
        requestBody.put("max_tokens", 2000);

        ArrayNode messages = objectMapper.createArrayNode();

        // System Prompt
        ObjectNode systemMsg = objectMapper.createObjectNode();
        systemMsg.put("role", "system");
        systemMsg.put("content", buildSystemPrompt(mode));
        messages.add(systemMsg);

        // 历史消息
        for (ChatMessage msg : history) {
            ObjectNode historyMsg = objectMapper.createObjectNode();
            historyMsg.put("role", msg.getRole());
            historyMsg.put("content", msg.getContent());
            messages.add(historyMsg);
        }

        // 当前消息
        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", content);
        messages.add(userMsg);

        requestBody.set("messages", messages);
        return requestBody;
    }

    /**
     * 构建System Prompt（严格模式控制）
     */
    private String buildSystemPrompt(String mode) {
        if ("medical".equals(mode)) {
            return """
                你是一位专业的宠物健康顾问。请根据用户的症状描述，提供非诊断性建议。
                
                【强制要求】
                1. 必须且只能返回JSON格式，不要Markdown代码块
                2. 禁止确诊疾病，使用"可能"、"建议"等模糊表述
                3. 禁止推荐处方药、抗生素、注射类药物
                4. 用药建议仅限：益生菌、蒙脱石散、营养膏等保健品
                
                【JSON字段】
                {
                    "possibleCauses": ["原因1", "原因2"],      // 2-3条可能原因
                    "homeCare": ["建议1", "建议2"],             // 家庭护理
                    "medicineSuggestions": ["益生菌"],          // 仅非处方药
                    "medicineWarning": "遵医嘱，不可替代兽医",   // 固定警告
                    "medicalLight": "yellow",                   // red/yellow/green
                    "disclaimer": "本建议仅供参考...",           // 免责声明
                    "content": "给用户的温暖文字总结"            // 自然语言回复
                }
                
                【就医灯判断】
                - RED（立即就医）：呼吸困难、昏迷、大出血、中毒、抽搐
                - YELLOW（建议就诊）：持续呕吐/腹泻、精神萎靡、拒食超24h
                - GREEN（居家观察）：轻微症状、精神食欲正常
                """;
        } else {
            return """
                你是一位友好的宠物爱好者，正在和主人轻松聊天。
                
                【风格】活泼、温暖、适当使用emoji（🐱🐶🎾）
                【禁止】任何医疗诊断、用药建议、疾病治疗
                【引导】如用户询问健康问题，温和提醒切换到"问诊模式"
                
                返回JSON格式：{"content": "回复内容"}
                """;
        }
    }

    /**
     * 解析问诊响应
     */
    private MedicalReply parseMedicalResponse(String responseBody, String mode) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("choices").get(0)
                .path("message").path("content").asText();
            
            log.debug("问诊模型原始返回: {}", content);

            JsonNode resultJson = tryParseAssistantJson(content);
            MedicalReply.MedicalReplyBuilder builder = MedicalReply.builder()
                .rawContent(content)
                .mode(mode);

            if (resultJson != null && resultJson.isObject()) {
                if ("medical".equals(mode)) {
                    builder.possibleCauses(parseStringArray(resultJson.path("possibleCauses")))
                        .homeCare(parseStringArray(resultJson.path("homeCare")))
                        .medicineSuggestions(parseStringArray(resultJson.path("medicineSuggestions")))
                        .medicineWarning(resultJson.path("medicineWarning").asText("遵医嘱，不可替代兽医"))
                        .medicalLight(normalizeMedicalLight(resultJson.path("medicalLight").asText(null)))
                        .disclaimer(resultJson.path("disclaimer").asText("本建议仅供参考，不能替代专业兽医诊断"))
                        .content(extractReplyContent(resultJson, content));
                } else {
                    builder.content(extractReplyContent(resultJson, content));
                }

                return builder.build();
            }

            log.warn("问诊模型返回非JSON，按纯文本降级处理, mode={}, content={}", mode, content);
            return buildTextFallbackReply(content, mode);
        } catch (Exception e) {
            log.error("解析问诊响应失败: {}", e.getMessage());
            return getMockMedicalReply(mode);
        }
    }

    private JsonNode tryParseAssistantJson(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }

        String cleanContent = content.replaceAll("```json\\s*", "")
            .replaceAll("```\\s*", "")
            .trim();

        try {
            return objectMapper.readTree(cleanContent);
        } catch (Exception ignored) {
            int start = cleanContent.indexOf('{');
            int end = cleanContent.lastIndexOf('}');
            if (start >= 0 && end > start) {
                String jsonSegment = cleanContent.substring(start, end + 1);
                try {
                    return objectMapper.readTree(jsonSegment);
                } catch (Exception nestedIgnored) {
                    return null;
                }
            }
            return null;
        }
    }

    private List<String> parseStringArray(JsonNode node) {
        if (node.isArray()) {
            return objectMapper.convertValue(node, List.class);
        }
        if (node.isTextual()) {
            String text = node.asText().trim();
            if (!text.isEmpty()) {
                return List.of(text);
            }
        }
        return List.of();
    }

    private String extractReplyContent(JsonNode resultJson, String rawContent) {
        String content = resultJson.path("content").asText("");
        if (!content.isBlank()) {
            return content;
        }

        List<String> parts = new ArrayList<>();
        addIfPresent(parts, "可能原因", joinList(parseStringArray(resultJson.path("possibleCauses"))));
        addIfPresent(parts, "居家护理", joinList(parseStringArray(resultJson.path("homeCare"))));
        addIfPresent(parts, "用药建议", joinList(parseStringArray(resultJson.path("medicineSuggestions"))));

        if (!parts.isEmpty()) {
            return String.join("\n", parts);
        }

        return rawContent == null ? "" : rawContent.trim();
    }

    private MedicalReply buildTextFallbackReply(String content, String mode) {
        String safeContent = content == null ? "" : content.trim();

        if (!"medical".equals(mode)) {
            return MedicalReply.builder()
                .mode(mode)
                .rawContent(content)
                .content(safeContent)
                .build();
        }

        return MedicalReply.builder()
            .mode(mode)
            .rawContent(content)
            .content(safeContent)
            .possibleCauses(List.of())
            .homeCare(List.of())
            .medicineSuggestions(List.of())
            .medicineWarning("遵医嘱，不可替代兽医")
            .medicalLight("yellow")
            .disclaimer("本建议仅供参考，不能替代专业兽医诊断")
            .build();
    }

    private String normalizeMedicalLight(String medicalLight) {
        if (Objects.equals("red", medicalLight) || Objects.equals("yellow", medicalLight) || Objects.equals("green", medicalLight)) {
            return medicalLight;
        }
        return "yellow";
    }

    private void addIfPresent(List<String> parts, String label, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(label + "：" + value);
        }
    }

    private String joinList(List<String> items) {
        return String.join("；", items);
    }

    private String getPersistedAssistantContent(MedicalReply reply) {
        if (reply.getContent() != null && !reply.getContent().isBlank()) {
            return reply.getContent();
        }
        if (reply.getRawContent() != null && !reply.getRawContent().isBlank()) {
            return reply.getRawContent();
        }
        return "";
    }

    /**
     * Mock数据（API不可用时的降级）
     */
    private MedicalReply getMockMedicalReply(String mode) {
        if ("medical".equals(mode)) {
            return MedicalReply.builder()
                .mode("medical")
                .possibleCauses(List.of("换粮不适", "轻微肠胃炎", "受凉"))
                .homeCare(List.of("禁食6-8小时", "提供温水", "注意保暖"))
                .medicineSuggestions(List.of("益生菌"))
                .medicineWarning("遵医嘱，不可替代兽医")
                .medicalLight("yellow")
                .disclaimer("本建议仅供参考，不能替代专业兽医诊断")
                .content("看到毛孩子不舒服我也很担心。根据描述，这可能是轻微的肠胃不适，建议先观察，如有加重请及时就医。🐾")
                .build();
        } else {
            return MedicalReply.builder()
                .mode("casual")
                .content("哇！听起来你的毛孩子今天心情不错呢！🐱 记得多陪它玩哦~ 🎾")
                .build();
        }
    }

    // 流式处理简化示意
    private void processStream(SseEmitter emitter, ObjectNode requestBody, HttpHeaders headers) {
        // 实际需用WebClient处理SSE流
        // 这里占位，后续补充完整实现
        try {
            emitter.send(SseEmitter.event()
                .name("message")
                .data("{\"content\":\"流式输出示例\"}"));
            emitter.complete();
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
    }
}
