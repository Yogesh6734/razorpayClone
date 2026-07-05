package com.yogesh.razorpay.payment.dto.request;

import com.yogesh.razorpay.common.entity.Money;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Map;

public record CreateOrderRequest(
        @NotNull(message = "Amount is required")
        Money amount,

        @Size(max = 100)
        String receipt,

        //to store customer details or any other details from merchant end
        Map<String, Object> notes,

        LocalDateTime expiresAt
) {
}
