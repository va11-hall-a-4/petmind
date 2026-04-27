package com.petmind.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OssService {

    private static final Logger log = LoggerFactory.getLogger(OssService.class);
    private static final long PRESIGNED_URL_EXPIRE_MILLIS = 24 * 60 * 60 * 1000L;

    @Value("${petmind.aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${petmind.aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${petmind.aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${petmind.aliyun.oss.bucket-name}")
    private String bucketName;

    /**
     * 上传文件到 OSS
     *
     * @param file 文件
     * @param folder 文件夹路径 (例如 "pets/" 或 "posts/")
     * @return 文件的可访问签名 URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        OSS ossClient = createClient();

        try {
            InputStream inputStream = file.getInputStream();
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = folder + UUID.randomUUID().toString() + extension;

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());

            // 上传
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, inputStream, metadata);
            ossClient.putObject(putObjectRequest);

            return resolveAccessibleUrl(ossClient, buildObjectUrl(fileName));

        } catch (Exception e) {
            log.error("OSS upload failed: {}", e.getMessage());
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    public String resolveAccessibleUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return rawUrl;
        }

        OSS ossClient = createClient();
        try {
            return resolveAccessibleUrl(ossClient, rawUrl);
        } finally {
            ossClient.shutdown();
        }
    }

    public List<String> resolveAccessibleUrls(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return urls;
        }

        OSS ossClient = createClient();
        try {
            List<String> resolvedUrls = new ArrayList<>(urls.size());
            for (String url : urls) {
                resolvedUrls.add(resolveAccessibleUrl(ossClient, url));
            }
            return resolvedUrls;
        } finally {
            ossClient.shutdown();
        }
    }

    public String normalizeStoredUrl(String url) {
        if (url == null || url.isBlank()) {
            return url;
        }

        String objectKey = extractObjectKey(url);
        if (objectKey == null) {
            return url;
        }

        return buildObjectUrl(objectKey);
    }

    public List<String> normalizeStoredUrls(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return urls;
        }

        List<String> normalizedUrls = new ArrayList<>(urls.size());
        for (String url : urls) {
            normalizedUrls.add(normalizeStoredUrl(url));
        }
        return normalizedUrls;
    }

    private String resolveAccessibleUrl(OSS ossClient, String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return rawUrl;
        }

        String objectKey = extractObjectKey(rawUrl);
        if (objectKey == null) {
            return rawUrl;
        }

        try {
            URL signedUrl = ossClient.generatePresignedUrl(
                    bucketName,
                    objectKey,
                    new Date(System.currentTimeMillis() + PRESIGNED_URL_EXPIRE_MILLIS)
            );
            return signedUrl.toString();
        } catch (Exception e) {
            log.warn("生成 OSS 临时访问链接失败, 使用原始链接: {}", rawUrl, e);
            return rawUrl;
        }
    }

    private String extractObjectKey(String rawUrl) {
        try {
            URI uri = URI.create(rawUrl);
            String expectedHost = bucketName + "." + endpoint;
            if (uri.getHost() == null || !expectedHost.equalsIgnoreCase(uri.getHost())) {
                return null;
            }

            String path = uri.getPath();
            if (path == null || path.isBlank() || "/".equals(path)) {
                return null;
            }

            return path.startsWith("/") ? path.substring(1) : path;
        } catch (Exception e) {
            log.warn("解析 OSS 对象路径失败: {}", rawUrl, e);
            return null;
        }
    }

    private String buildObjectUrl(String objectKey) {
        return "https://" + bucketName + "." + endpoint + "/" + objectKey;
    }

    private OSS createClient() {
        return new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }
}
