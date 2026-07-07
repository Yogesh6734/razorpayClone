package com.yogesh.razorpay.payment.processor;

import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorResponse;

public interface PaymentProcessor {

    PaymentProcessorResponse charge(PaymentProcessorRequest request);
}
