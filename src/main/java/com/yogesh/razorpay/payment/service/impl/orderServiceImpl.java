package com.yogesh.razorpay.payment.service.impl;

import com.yogesh.razorpay.common.enums.EventAggregateType;
import com.yogesh.razorpay.common.enums.OrderStatus;
import com.yogesh.razorpay.common.exception.BusinessRuleViolationException;
import com.yogesh.razorpay.common.exception.DuplicateResourceException;
import com.yogesh.razorpay.common.exception.ResourceNotFoundException;
import com.yogesh.razorpay.merchant.service.CustomerService;
import com.yogesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.yogesh.razorpay.payment.dto.response.OrderResponse;
import com.yogesh.razorpay.payment.dto.response.PaymentResponse;
import com.yogesh.razorpay.payment.entity.OrderRecord;
import com.yogesh.razorpay.payment.entity.Payment;
import com.yogesh.razorpay.payment.mapper.OrderMapper;
import com.yogesh.razorpay.payment.mapper.PaymentMapper;
import com.yogesh.razorpay.payment.outbox.OutboxEventPublisher;
import com.yogesh.razorpay.payment.repository.OrderRepository;
import com.yogesh.razorpay.payment.repository.PaymentRepository;
import com.yogesh.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class orderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final CustomerService customerService;
    private final OutboxEventPublisher outboxEventPublisher;

    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    @Override
    @Transactional
    public OrderResponse create(UUID merchantId, CreateOrderRequest request) {

        if (request.receipt()!= null && orderRepository.existsByMerchantIdAndReceipt(merchantId, request.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE","Order with receipt already exists: "+ request.receipt());
        }

        UUID customerId = null;

        if(request.customer()!= null){
            customerId= customerService.findOrCreate(
                    merchantId,
                    request.customer().name(),
                    request.customer().email(),
                    request.customer().phone()
            );
        }

        OrderRecord orderRecord = OrderRecord.builder()
                .receipt(request.receipt())
                .amount(request.amount())
                .notes(request.notes())
                .merchantId(merchantId)
                .customerId(customerId)
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(request.expiresAt()!= null ? request.expiresAt() :
                        LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
                .build();

      orderRecord =  orderRepository.save(orderRecord);

      outboxEventPublisher.publish(EventAggregateType.ORDER, orderRecord.getId(), "ORDER_CREATED",
              Map.of(
                        "orderId", orderRecord.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", orderRecord.getOrderStatus().name(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency()

              ));

      return orderMapper.toResponse(orderRecord);

    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord order= orderRepository.findByIdAndMerchantId(orderId,merchantId).
                orElseThrow(() -> new ResourceNotFoundException("Order",orderId));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord order= orderRepository.findByIdAndMerchantId(orderId,merchantId).
                orElseThrow(() -> new ResourceNotFoundException("Order",orderId));
        if (order.getOrderStatus()  == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessRuleViolationException("ORDER_CANNOT_CANCEL", "Cannot cancel order with status: " + order.getOrderStatus());
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);

        outboxEventPublisher.publish(EventAggregateType.ORDER, order.getId(), "ORDER_CANCELLED",
                Map.of(
                        "orderId", order.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", order.getOrderStatus().name(),
                        "amountUnits", order.getAmount().getAmountUnits(),
                        "amountCurrency", order.getAmount().getCurrency()

                ));

        return orderMapper.toResponse(order);
    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        OrderRecord order= orderRepository.findByIdAndMerchantId(orderId,merchantId).
                orElseThrow(() -> new ResourceNotFoundException("Order",orderId));

        List<Payment> paymentList = paymentRepository.findByOrder_Id(orderId);

        return paymentMapper.toResponseList(paymentList);
    }
}
