package com.yogesh.razorpay.operations.webhook;

import com.yogesh.razorpay.common.enums.WebhookEventStatus;
import com.yogesh.razorpay.operations.entity.DlqEvent;
import com.yogesh.razorpay.operations.entity.WebhookEvent;
import com.yogesh.razorpay.operations.repository.DlqEventRepository;
import com.yogesh.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDlqRecorder {

    private final WebhookEventRepository webhookEventRepository;
    private final DlqEventRepository dlqEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAfterAttemptsExhausted(WebhookEvent webhookEvent, String finalError){
        webhookEvent.setStatus(WebhookEventStatus.DEAD);
        webhookEventRepository.save(webhookEvent);

        log.info("event marked dead.");

        DlqEvent dlqEvent = DlqEvent.builder()
                .webhookEvent(webhookEvent)
                .merchantId(webhookEvent.getMerchantId())
                .finalError(finalError.substring(0, Math.min(finalError.length(), 1000))) // Truncate to 1000 chars
                .payload(webhookEvent.getPayload())
                .build();

        dlqEventRepository.save(dlqEvent);
        log.info("event saved in dlq");
    }

    public void recordConsumerFail(ConsumerRecord<String, Map<String, Object>> record, String error) {

        Map<String, Object> envelope = record.value();
        UUID merchantId = null;
        try{
            Map<String, Object> data = (Map<String, Object>) envelope.get("data");
            Object merchantIdRaw = data!= null ? data.get("merchantId") : null;

            if(merchantIdRaw!= null){
                merchantId = UUID.fromString(merchantIdRaw.toString());
            }

        }catch (Exception ignored){

        }

        DlqEvent dlqEvent = DlqEvent.builder()
                .webhookEvent(null)
                .merchantId(merchantId)
                .finalError(error)
                .payload(envelope!=null ? envelope : Map.of())
                .build();

        dlqEventRepository.save(dlqEvent);
    }
}
