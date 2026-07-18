package com.yogesh.razorpay.payment.simulator;

import com.yogesh.razorpay.common.enums.ChaosMode;
import com.yogesh.razorpay.common.enums.PaymentMethod;
import com.yogesh.razorpay.payment.entity.Payment;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "payment.simulator")
@Getter
@Setter
public class SimulatorConfig {

    private Integer pollIntervalMs = 2000;
    private ChaosMode chaosMode = ChaosMode.NORMAL;

    //variable name should match with application properties
    private Map<String, MethodSimulatorConfig> methods = new HashMap<>();


    public SimulatorConfig.MethodSimulatorConfig configFor(PaymentMethod paymentMethod){
        return methods.getOrDefault(paymentMethod.name(), new MethodSimulatorConfig());
    }

    @Getter
    @Setter
    public static class MethodSimulatorConfig{
        private Integer successRate = 80;
        private Integer minDelaySeconds = 1;
        private Integer maxDelaySeconds = 5;
    }


}
