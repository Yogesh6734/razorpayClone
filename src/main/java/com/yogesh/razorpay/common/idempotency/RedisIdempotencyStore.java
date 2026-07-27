package com.yogesh.razorpay.common.idempotency;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisIdempotencyStore implements IdempotencyStore{

    private static final String PREFIX = "idempotency:";
    private final StringRedisTemplate redis;

    @Override
    public boolean setIfAbsent(String key, Duration ttl) {
        try{
            //this in_progress will act as distributed lock not normal java lock
            //if multiple pod running of same spring boot server all of them will be
            //to acquire lock. so it return true if key is absent and it set the key with in_progress
            Boolean set = redis.opsForValue().setIfAbsent(PREFIX+key, IN_PROGRESS, ttl);
            return Boolean.TRUE.equals(set);
        }catch (DataAccessException e){
            log.warn("Idempotency store unavailable, failing open for key: {}. Error: {}", key, e.getMessage());
            //failing open means if redis is down or unavailable we will allow the request to proceed
            //failing close means if redis is down or unavailable we will reject the request to
            // proceed and wwe will throw exception
            return true;
        }
    }

    @Override
    public void store(String key, String value, Duration ttl) {
        try{
            redis.opsForValue().set(PREFIX+key, value, ttl);
        }catch (DataAccessException e){
            log.warn("Failed to persist, failing open for key: {}. Error: {}", key, e.getMessage());
        }
    }

    @Override
    public Optional<String> get(String key) {
        try{
            return Optional.ofNullable(redis.opsForValue().get(PREFIX+key));
        }catch (DataAccessException e){
            log.warn("failed to get value from idempotency store, failing open for key: {}. Error: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void delete(String key) {
        try{
            redis.delete(PREFIX+key);
        }catch (DataAccessException e){
            log.warn("failed to delete for key: {}. Error: {}", key, e.getMessage());
        }
    }
}
