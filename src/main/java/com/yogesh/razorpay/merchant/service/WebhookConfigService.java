package com.yogesh.razorpay.merchant.service;

import com.yogesh.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.yogesh.razorpay.merchant.dto.response.WebhookConfigResponse;

import java.util.List;
import java.util.UUID;

public interface WebhookConfigService {

    WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request);

    WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request);

    List<WebhookConfigResponse> list(UUID merchantId);

    WebhookConfigResponse getById(UUID merchantId, UUID configId);

    void delete(UUID merchantId, UUID configId);


}
