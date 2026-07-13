package com.yogesh.razorpay.payment.simulator;

import com.yogesh.razorpay.common.enums.PaymentStatus;
import com.yogesh.razorpay.payment.entity.Payment;
import com.yogesh.razorpay.payment.repository.PaymentRepository;
import com.yogesh.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class BankCallbackSimulator {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SimulatorConfig simulatorConfig;

    @Scheduled(fixedDelayString = "${payment.simulator.poll-interval-ms:5000")
    public void processCallbacks(){
        LocalDateTime globalWindow = LocalDateTime.now().minusSeconds(1);

       List<Payment> candidates = paymentRepository.findByStatusAndCreatedAtBefore(
               PaymentStatus.AUTHORIZING, globalWindow);

       for(Payment payment: candidates){
           simulateCallback(payment);
       }
    }

    private void simulateCallback(Payment payment){

    }
}
