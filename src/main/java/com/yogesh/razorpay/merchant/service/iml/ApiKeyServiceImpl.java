package com.yogesh.razorpay.merchant.service.iml;


import com.yogesh.razorpay.common.exception.ResourceNotFoundException;
import com.yogesh.razorpay.common.util.RandomizerUtil;
import com.yogesh.razorpay.merchant.dto.request.CreateApiKeyRequest;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import com.yogesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.yogesh.razorpay.merchant.entity.ApiKey;
import com.yogesh.razorpay.merchant.entity.Merchant;
import com.yogesh.razorpay.merchant.repository.ApiKeyRepository;
import com.yogesh.razorpay.merchant.repository.MerchantRepository;
import com.yogesh.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private  final MerchantRepository merchantRepository;

    @Override
    public ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request) {

        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(
                () -> new ResourceNotFoundException("merchant", merchantId)
        );

        String keyId = "rzp_"+request.environment().name().toLowerCase()+"_"+ RandomizerUtil.randomBase64(24);
        String rawSecret = RandomizerUtil.randomBase64(40);

        ApiKey apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId(keyId)
                .keySecretHash(rawSecret)
                .environment(request.environment())
                .build();

        apiKey = apiKeyRepository.save(apiKey);

        return new ApiKeyCreateResponse(apiKey.getId(), keyId, rawSecret, request.environment());

    }

    @Override
    public List<ApiKeyResponse> getMerchantApiKeys(UUID merchantId) {
        return List.of();
    }
}
