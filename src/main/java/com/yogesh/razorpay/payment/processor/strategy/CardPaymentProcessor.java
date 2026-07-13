package com.yogesh.razorpay.payment.processor.strategy;

import com.yogesh.razorpay.common.util.RandomizerUtil;
import com.yogesh.razorpay.payment.processor.PaymentProcessor;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.yogesh.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {

    public static final String PAN_CARD_DECLINED = "40000000000002";
    public static final String PAN_CARD_EXPIRED = "40000000000003";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {

        String pan = request.pan();

        if (PAN_CARD_DECLINED.equals(pan)){
            log.warn("Card declined for payment pan: {}", request.pan());
            return new PaymentProcessorResponse.Failure("CARD_DECLINED",
                    "card declined by bank");
        }

        if(PAN_CARD_EXPIRED.equals(pan)){
            log.warn("Card expired for payment pan: {}", request.pan());
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED",
                    "card expired");
        }

        String processorReference = "CARD_PROCESSOR_" + RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorReference);
    }
}
