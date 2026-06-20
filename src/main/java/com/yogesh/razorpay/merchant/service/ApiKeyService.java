package com.yogesh.razorpay.merchant.service;

import com.yogesh.razorpay.merchant.dto.request.CreateApiKeyRequest;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyResponse;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public interface ApiKeyService {
    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);

    List<ApiKeyResponse> getMerchantApiKeys(UUID merchantId);

    void disableMerchantApiKey(UUID merchantId, UUID keyId);

    ApiKeyCreateResponse rotateMerchantApiKey(UUID merchantId, UUID keyId);
}
