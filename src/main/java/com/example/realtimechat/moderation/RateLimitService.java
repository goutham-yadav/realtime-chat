package com.example.realtimechat.moderation;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;

    public boolean isAllowed(String key, int limitPerMinute) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String redisKey = "rate:" + key;
        Long count = ops.increment(redisKey);
        if (count != null && count == 1L) {
            redisTemplate.expire(redisKey, Duration.ofMinutes(1));
        }
        return count == null || count <= limitPerMinute;
    }
}

