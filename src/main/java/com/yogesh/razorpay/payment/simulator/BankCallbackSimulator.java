package com.yogesh.razorpay.payment.simulator;

import com.yogesh.razorpay.common.enums.ChaosMode;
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
import java.util.Locale;

@Component
@Slf4j
@RequiredArgsConstructor
public class BankCallbackSimulator {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SimulatorConfig simulatorConfig;

//    @Scheduled(fixedDelayString = "${payment.simulator.poll-interval-ms:5000}")
    public void processCallbacks(){
        LocalDateTime globalWindow = LocalDateTime.now().minusSeconds(1);

       List<Payment> candidates = paymentRepository.findByStatusAndCreatedAtBefore(
               PaymentStatus.AUTHORIZING, globalWindow);

       for(Payment payment: candidates){
           simulateCallback(payment);
       }
    }

    private void simulateCallback(Payment payment){
        SimulatorConfig.MethodSimulatorConfig methodConfig = simulatorConfig.configFor(payment.getMethod());

        LocalDateTime dueAt = dueAt(payment, methodConfig);

        if (LocalDateTime.now().isBefore(dueAt)){
            return;
        }

        ChaosMode chaosMode = simulatorConfig.getChaosMode();

        switch (chaosMode){
            case SUCCESS -> resolve(payment, true);
            case FAILURE -> resolve(payment, false);
            case TIMEOUT -> {
                log.debug("Bank callback timeout for payment: {}", payment.getId());
            }
            case NORMAL, SLOW -> resolve(payment, shouldApprove(payment, methodConfig));
        }
    }

    private void resolve(Payment payment, boolean approve){
        if (approve){
            String bankReference = "SIM_BANK_REF_" + Math.abs(payment.getId().hashCode());
            paymentService.resolveAuthorization(payment.getId(), true, bankReference, null, null);
        } else {
            paymentService.resolveAuthorization(payment.getId(), false, null, "SIM_BANK_DECLINED", "Payment declined by bank simulator");
        }
    }

    private boolean shouldApprove(Payment payment, SimulatorConfig.MethodSimulatorConfig methodConfig){
        int successRate = methodConfig.getSuccessRate();
        int hash = Math.abs(payment.getId().hashCode());
        int mod = hash % 100;

        return mod < successRate;
    }

    private LocalDateTime dueAt(Payment payment, SimulatorConfig.MethodSimulatorConfig methodConfig){
       int range = methodConfig.getMaxDelaySeconds() - methodConfig.getMinDelaySeconds();
       int delaySeconds = methodConfig.getMinDelaySeconds() + Math.abs(payment.getId().hashCode())
               % (range+1);

       if (simulatorConfig.getChaosMode() == ChaosMode.SLOW){
              delaySeconds *= 2;
        }

       return payment.getCreatedAt().plusSeconds(delaySeconds);

    }
}
