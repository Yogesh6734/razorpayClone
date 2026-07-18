package com.yogesh.razorpay.payment.gateway;

import com.yogesh.razorpay.common.enums.PaymentMethod;
import com.yogesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.yogesh.razorpay.payment.gateway.dto.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {

    private final Map<PaymentMethod, PaymentAdapter> paymentAdapters;

    public PaymentResult initiate(PaymentRequest request){

        PaymentAdapter adapter = paymentAdapters.get(request.method());

        if (adapter == null){
            throw new IllegalArgumentException("No payment adapter found for method: " + request.method());
        }
        return adapter.initiate(request);
    }

    public PaymentResult capture(PaymentMethod method, UUID paymentId) {

        PaymentAdapter adapter = paymentAdapters.get(method);

        if (adapter == null){
            throw new IllegalArgumentException("No payment adapter found for method: " + method);
        }
        return adapter.capture(paymentId);
    }
}
