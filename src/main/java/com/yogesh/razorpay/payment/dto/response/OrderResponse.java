package com.yogesh.razorpay.payment.dto.response;

import com.yogesh.razorpay.common.Money;
import com.yogesh.razorpay.common.enums.OrderStatus;
import com.yogesh.razorpay.payment.service.OrderService;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID merchantId,
        String receipt,
        Money amount,
        OrderStatus orderStatus,
        Integer attempts,
        Map<String,Object> notes,
        LocalDateTime expiresAt,
        LocalDateTime createdAt
) {
}
