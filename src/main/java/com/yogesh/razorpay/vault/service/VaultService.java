package com.yogesh.razorpay.vault.service;

import com.yogesh.razorpay.common.entity.Money;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.yogesh.razorpay.vault.dto.request.TokenizeRequest;
import com.yogesh.razorpay.vault.dto.response.TokenizeResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

public interface VaultService {

    TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId ,String token, Money amount, Map<String, Object> methodDetails);
}
