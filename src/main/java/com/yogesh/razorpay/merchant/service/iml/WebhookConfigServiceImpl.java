package com.yogesh.razorpay.merchant.service.iml;

import com.yogesh.razorpay.common.exception.ResourceNotFoundException;
import com.yogesh.razorpay.common.util.RandomizerUtil;
import com.yogesh.razorpay.merchant.api.MerchantWebhookApi;
import com.yogesh.razorpay.merchant.dto.request.UpdateWebhookConfigRequest;
import com.yogesh.razorpay.merchant.dto.response.WebhookConfigResponse;
import com.yogesh.razorpay.common.dto.WebhookTarget;
import com.yogesh.razorpay.merchant.entity.Merchant;
import com.yogesh.razorpay.merchant.entity.MerchantWebhookConfig;
import com.yogesh.razorpay.merchant.mapper.WebhookConfigMapper;
import com.yogesh.razorpay.merchant.repository.MerchantRepository;
import com.yogesh.razorpay.merchant.repository.WebhookConfigRepository;
import com.yogesh.razorpay.merchant.service.WebhookConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookConfigServiceImpl implements WebhookConfigService, MerchantWebhookApi {

    private final WebhookConfigRepository webhookConfigRepository;
    private final MerchantRepository merchantRepository;
    private final BytesEncryptor bytesEncryptor;
    private final WebhookConfigMapper mapper;

    @Override
    public WebhookConfigResponse create(UUID merchantId, UpdateWebhookConfigRequest request) {

        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(
                () -> new ResourceNotFoundException("Merchant", merchantId)
        );

        String rawSecret = RandomizerUtil.randomBase64(32);
        byte[] rawSecretBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        String encryptedSecret = Base64.getEncoder().encodeToString(
                bytesEncryptor.encrypt(rawSecretBytes));

        MerchantWebhookConfig config = MerchantWebhookConfig.builder()
                .merchant(merchant)
                .targetUrl(request.targetUrl())
                .webhookSecret(encryptedSecret)
                .enabled(true)
                .eventTypes(request.eventTypes())
                .build();


        config = webhookConfigRepository.save(config);
        return mapper.toResponse(config, rawSecret);
    }

    @Override
    @Transactional
    public WebhookConfigResponse update(UUID merchantId, UUID configId, UpdateWebhookConfigRequest request) {

        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        config.setTargetUrl(request.targetUrl());
        config.setEventTypes(request.eventTypes());
        log.info("MerchantWebhookConfig updated for merchantId: {}, configId: {}", merchantId, configId);

        return mapper.toResponse(config, null);

    }

    private MerchantWebhookConfig requiredOwnedConfig(UUID merchantId, UUID configId) {

        return webhookConfigRepository.findByIdAndMerchant_Id(configId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("MerchantWebhookConfig", configId));
    }

    @Override
    public List<WebhookConfigResponse> list(UUID merchantId) {
            return webhookConfigRepository.findByMerchant_Id(merchantId).stream()
                    .map(config -> mapper.toResponse(config, null))
                    .toList();
    }

    @Override
    public WebhookConfigResponse getById(UUID merchantId, UUID configId) {

        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        return mapper.toResponse(config, null);
    }

    @Override
    public void delete(UUID merchantId, UUID configId) {
        MerchantWebhookConfig config = requiredOwnedConfig(merchantId, configId);
        webhookConfigRepository.delete(config);
        log.info("MerchantWebhookConfig deleted for merchantId: {}, configId: {}", merchantId, configId);
    }

    @Override
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType) {

       return webhookConfigRepository.findByMerchant_IdAndEnabledTrue(merchantId).stream()
                .filter(config -> config.isSubscribedToEvent(eventType))
                .map(config ->{

                    byte[] cipherBytes = Base64.getDecoder().decode(config.getWebhookSecret());

                    byte[] decryptedSecretBytes = bytesEncryptor.decrypt(cipherBytes);
                    return new WebhookTarget(config.getId(), config.getTargetUrl(),
                        new String(decryptedSecretBytes, StandardCharsets.UTF_8));
                })
                .toList();
    }
}
