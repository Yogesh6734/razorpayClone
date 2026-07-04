package com.yogesh.razorpay.payment.controller;

import com.yogesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.yogesh.razorpay.payment.dto.response.OrderResponse;
import com.yogesh.razorpay.payment.repository.OrderRepository;
import com.yogesh.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    UUID merchantId = UUID.fromString("cdc91c21-746d-49b4-8098-c7a0996ae99e");

    @PostMapping
    public ResponseEntity< OrderResponse> create(@RequestBody CreateOrderRequest request){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(merchantId, request));
    }
}
