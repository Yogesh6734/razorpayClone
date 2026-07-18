package com.yogesh.razorpay.merchant.controller;

import com.yogesh.razorpay.merchant.dto.request.CreateApiKeyRequest;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.yogesh.razorpay.merchant.security.MerchantContext;
import com.yogesh.razorpay.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/v1/merchants/api-keys")
@RequiredArgsConstructor
@RestController
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<ApiKeyCreateResponse> create(@Valid @RequestBody CreateApiKeyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apiKeyService.create(merchantContext.getMerchantId(), request));
    }


    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getMerchantApiKeys() {
        return ResponseEntity.ok(apiKeyService.getMerchantApiKeys(merchantContext.getMerchantId()));
    }

    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> disableMerchantApiKey(@PathVariable UUID keyId) {
        apiKeyService.disableMerchantApiKey(merchantContext.getMerchantId(), keyId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{keyId}/rotate")
    public ResponseEntity<ApiKeyCreateResponse> rotate(@PathVariable UUID keyId){
        return ResponseEntity.ok(apiKeyService.rotateMerchantApiKey(merchantContext.getMerchantId(), keyId));
    }
}
