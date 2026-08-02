package com.yogesh.razorpay.merchant.cache;

import com.yogesh.razorpay.merchant.entity.ApiKey;

import java.util.Optional;

public interface ApiKeyCache {

    Optional<ApiKeyCacheEntry> get(String keyId);

    void put(String keyId, ApiKeyCacheEntry apiKeyCacheEntry);

    void evict(String keyId);
}
