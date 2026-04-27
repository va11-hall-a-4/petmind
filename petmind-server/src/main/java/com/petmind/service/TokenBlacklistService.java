package com.petmind.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "petmind:auth:blacklist:";

    private final StringRedisTemplate redisTemplate;

    public void blacklistToken(String token, long ttlMillis) {
        if (token == null || token.isBlank() || ttlMillis <= 0) {
            return;
        }

        try {
            redisTemplate.opsForValue().set(buildKey(token), "1", Duration.ofMillis(ttlMillis));
        } catch (Exception e) {
            log.error("写入 JWT 黑名单失败", e);
            throw new RuntimeException("注销失败，请稍后重试");
        }
    }

    public boolean isBlacklisted(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Boolean exists = redisTemplate.hasKey(buildKey(token));
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.warn("读取 JWT 黑名单失败，按未拉黑处理", e);
            return false;
        }
    }

    private String buildKey(String token) {
        return KEY_PREFIX + DigestUtils.md5DigestAsHex(token.getBytes(StandardCharsets.UTF_8));
    }
}
