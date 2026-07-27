package com.yogesh.razorpay.merchant.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisApiKeyCache implements ApiKeyCache{

    private static final String PREFIX = "apikey:";

    private static final Duration TTL  = Duration.ofMinutes(5);

    private final StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper;

    @Override
    public Optional<ApiKeyCacheEntry> get(String keyId) {
        try{
            String json = stringRedisTemplate.opsForValue().get(PREFIX + keyId);

            if (json == null){
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, ApiKeyCacheEntry.class));
        }catch (Exception e){
            log.warn("ApiKey cache get failed for keyId: {}. Error: {}", keyId, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String keyId, ApiKeyCacheEntry apiKeyCacheEntry) {
            try {
                stringRedisTemplate.opsForValue().set(PREFIX + keyId, objectMapper.writeValueAsString(apiKeyCacheEntry), TTL);
            }catch (Exception e){
                log.warn("ApiKey cache put failed for keyId: {}. Error: {}", keyId, e.getMessage());
            }
    }

    @Override
    public void evict(String keyId) {
        stringRedisTemplate.delete(PREFIX+keyId);
    }
}
