package com.yogesh.razorpay.merchant.controller;

import com.yogesh.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.yogesh.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.yogesh.razorpay.merchant.security.MerchantContext;
import com.yogesh.razorpay.merchant.service.WebhookConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/merchants/webhooks")
public class WebhookConfigController {

    private final WebhookConfigService webhookConfigService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<WebhookConfigResponse> create(@Valid @RequestBody UpdateWebhookConfigRequest request) {
        WebhookConfigResponse response = webhookConfigService.create( merchantContext.getMerchantId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WebhookConfigResponse> getById(@PathVariable UUID id) {
        WebhookConfigResponse response = webhookConfigService.getById( merchantContext.getMerchantId(), id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<WebhookConfigResponse>> list() {
        List<WebhookConfigResponse> response = webhookConfigService.list( merchantContext.getMerchantId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WebhookConfigResponse> update(@Valid @RequestBody UpdateWebhookConfigRequest request, @PathVariable UUID id) {
        WebhookConfigResponse response = webhookConfigService.update(merchantContext.getMerchantId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        webhookConfigService.delete(merchantContext.getMerchantId(), id);
        return ResponseEntity.noContent().build();
    }
}
