package com.yogesh.razorpay.payment.service.impl;

import com.yogesh.razorpay.common.enums.OrderStatus;
import com.yogesh.razorpay.common.exception.DuplicateResourceException;
import com.yogesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.yogesh.razorpay.payment.dto.response.OrderResponse;
import com.yogesh.razorpay.payment.entity.OrderRecord;
import com.yogesh.razorpay.payment.repository.OrderRepository;
import com.yogesh.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class orderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    @Override
    public OrderResponse create(UUID merchantId, CreateOrderRequest request) {

        if (request.receipt()!= null && orderRepository.existsByMerchantIdAndReceipt(merchantId, request.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE","Order with receipt already exists: "+ request.receipt());
        }

        OrderRecord orderRecord = OrderRecord.builder()
                .receipt(request.receipt())
                .amount(request.amount())
                .notes(request.notes())
                .merchantId(merchantId)
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(request.expiresAt()!= null ? request.expiresAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
        .build();

      orderRecord =  orderRepository.save(orderRecord);

      return new OrderResponse(orderRecord.getId(),orderRecord.getMerchantId(),
              orderRecord.getReceipt(),orderRecord.getAmount(),orderRecord.getOrderStatus(),
              orderRecord.getAttempts(),orderRecord.getNotes(),orderRecord.getExpiresAt(),
              null);

    }
}
