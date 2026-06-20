package com.yogesh.razorpay.merchant.controller;

import com.yogesh.razorpay.merchant.dto.request.CreateApiKeyRequest;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.yogesh.razorpay.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/v1/merchants/{merchantId}/api-keys")
@RequiredArgsConstructor
@RestController
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    public ResponseEntity<ApiKeyCreateResponse> create(@PathVariable UUID merchantId,
                                                       @Valid @RequestBody CreateApiKeyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apiKeyService.create(merchantId, request));
    }


    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getMerchantApiKeys(@PathVariable UUID merchantId) {
        return ResponseEntity.ok(apiKeyService.getMerchantApiKeys(merchantId));
    }

    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> disableMerchantApiKey(@PathVariable UUID merchantId, @PathVariable UUID keyId) {
        apiKeyService.disableMerchantApiKey(merchantId, keyId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{keyId}/rotate")
    public ResponseEntity<ApiKeyCreateResponse> rotate(@PathVariable UUID merchantId, @PathVariable UUID keyId){
        return ResponseEntity.ok(apiKeyService.rotateMerchantApiKey(merchantId, keyId));
    }
}
