package com.yogesh.razorpay.payment.processor.strategy;

import com.yogesh.razorpay.payment.processor.PaymentProcessor;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorResponse;

public class CardPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        return null;
    }
}
