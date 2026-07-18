package com.yogesh.razorpay.payment.service;

import com.yogesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.yogesh.razorpay.payment.dto.response.PaymentResponse;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse initiate(UUID merchantId, PaymentInitRequest request);

    PaymentResponse capture(UUID merchantId, UUID paymentId);

    void resolveAuthorization(UUID paymentId, boolean approve, String bankReference, String errorCode, String errorDescription);
}
