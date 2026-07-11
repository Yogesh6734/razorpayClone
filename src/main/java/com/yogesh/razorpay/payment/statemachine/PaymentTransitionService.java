package com.yogesh.razorpay.payment.statemachine;

import com.yogesh.razorpay.common.enums.PaymentActor;
import com.yogesh.razorpay.common.enums.PaymentEvent;
import com.yogesh.razorpay.common.enums.PaymentStatus;
import com.yogesh.razorpay.payment.entity.Payment;
import com.yogesh.razorpay.payment.entity.PaymentTransitionLog;
import com.yogesh.razorpay.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent event){

        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), event);

        payment.setStatus(next);

        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .toStatus(next)
                .event(event)
                .actor(PaymentActor.SYSTEM)
                .occurredAt(LocalDateTime.now())
                .build();

        paymentTransitionLogRepository.save(log);
        return next;

    }
}
