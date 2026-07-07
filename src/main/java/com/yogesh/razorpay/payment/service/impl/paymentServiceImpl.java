package com.yogesh.razorpay.payment.service.impl;

import com.yogesh.razorpay.common.enums.OrderStatus;
import com.yogesh.razorpay.common.enums.PaymentStatus;
import com.yogesh.razorpay.common.exception.BusinessRuleViolationException;
import com.yogesh.razorpay.common.exception.ResourceNotFoundException;
import com.yogesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.yogesh.razorpay.payment.dto.response.PaymentResponse;
import com.yogesh.razorpay.payment.entity.OrderRecord;
import com.yogesh.razorpay.payment.entity.Payment;
import com.yogesh.razorpay.payment.gateway.PaymentGatewayRouter;
import com.yogesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.yogesh.razorpay.payment.gateway.dto.PaymentResult;
import com.yogesh.razorpay.payment.mapper.PaymentMapper;
import com.yogesh.razorpay.payment.repository.OrderRepository;
import com.yogesh.razorpay.payment.repository.PaymentRepository;
import com.yogesh.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class paymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request) {

        OrderRecord order = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()) );

        if (order.getOrderStatus() != OrderStatus.CREATED && order.getOrderStatus() != OrderStatus.ATTEMPTED){

            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE",
                    "Order cannot accept payment in status: " + order.getOrderStatus());

        }

        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts()+1);

        Payment payment = Payment.builder()
                .order(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .status(PaymentStatus.CREATED)
                .method(request.method())
                .methodDetails(request.methodDetails())
                .build();

        payment = paymentRepository.save(payment);

        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(), request.orderId(),
                merchantId, order.getAmount(),
                request.method(), request.methodDetails());

        PaymentResult result = paymentGatewayRouter.initiate(paymentRequest);
        
        switch (result) {
            case PaymentResult.Pending pending -> {
                payment.setProcessorReference(pending.registrationRef());
            }
            case PaymentResult.Failure failure -> {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Success success -> {
            }
        }

        payment = paymentRepository.save(payment);
        orderRepository.save(order);

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {

        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId,merchantId).
                orElseThrow(() -> new ResourceNotFoundException("Payment",paymentId));

        payment.setStatus(PaymentStatus.CAPTURING);

        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(),paymentId);

        if(paymentResult instanceof PaymentResult.Success success){

        } else if (paymentResult instanceof PaymentResult.Failure failure) {

        }

        return null;
    }
}
