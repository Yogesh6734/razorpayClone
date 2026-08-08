package com.yogesh.razorpay.operations.webhook;

import com.yogesh.razorpay.common.dto.WebhookTarget;
import com.yogesh.razorpay.common.enums.WebhookEventStatus;
import com.yogesh.razorpay.common.util.SignerUtil;
import com.yogesh.razorpay.merchant.api.MerchantWebhookApi;
import com.yogesh.razorpay.operations.entity.WebhookEvent;
import com.yogesh.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.CannotCreateTransactionException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Component
public class webhookKafkaConsumer {

    private final MerchantWebhookApi merchantWebhookApi;
    private final ObjectMapper objectMapper;
    private final SignerUtil signerUtil;
    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue webhookRetryQueue;
    private final WebhookDlqRecorder dlqRecorder;

    @KafkaListener(topics = {
        "${app.kafka.topics.order:order.events}",
        "${app.kafka.topics.payment:payment.events}",
        "${app.kafka.topics.refund:refund.events}",
        "${app.kafka.topics.settlement:settlements.events}"

    } )
    public void onWebhookEvent(ConsumerRecord<String, Map<String,Object>> record, Acknowledgment ack) {
        try {
            Map<String, Object> envelope = record.value();
            Map<String, Object> data = (Map<String, Object>) envelope.get("data");
            String eventType = (String) envelope.get("eventType");

            //test
            UUID merchantIdKey = UUID.fromString(record.key());
            log.info("merchant Id key from topic: {}", merchantIdKey);

            Object merchantIdInData = data.get("merchantId");
            log.info("merchant Id key from data in payload: {}", merchantIdInData);

            if(merchantIdInData== null){
                log.warn("No merchant id found, skipping event processing, eventType: {}", eventType);
                ack.acknowledge();
                return;
            }

            UUID merchantId = UUID.fromString(merchantIdInData.toString());

            List<WebhookTarget> targets = merchantWebhookApi.getActiveConfigsForEvent(merchantId, eventType);

            if(targets.isEmpty()){
                log.debug("No active webhook targets found for merchantId: {}, eventType: {}", merchantId, eventType);
                ack.acknowledge();
                return;
            }

            Map<String, Object> signatureData = Map.of("event", eventType, "payload", data);

            String signatureJson = objectMapper.writeValueAsString(signatureData);

            for(WebhookTarget target : targets){
                String signature = signerUtil.sign(signatureJson, target.webhookSecret());

                WebhookEvent webhookEvent = WebhookEvent.builder()
                        .merchantId(merchantId)
                        .targetUrl(target.targetUrl())
                        .eventType(eventType)
                        .payload(data)
                        .signature(signature)
                        .status(WebhookEventStatus.PENDING)
                        .nextRetryAt(LocalDateTime.now())
                        .build();

                webhookEventRepository.save(webhookEvent);
                webhookRetryQueue.enqueue(webhookEvent.getId(), LocalDateTime.now());
                log.info("created webhook event with id: {}",webhookEvent.getId());
            }
            ack.acknowledge();
        } catch (DataAccessException | CannotCreateTransactionException dbDown) {
            log.error("Due to DB down could not process the webhook event, will retry later, error: {}, record offset:{}", dbDown.getMessage(), record.offset());
        } catch (Exception logicError) {
            dlqRecorder.recordConsumerFail(record, logicError.getMessage());
            log.error("Error processing webhook event, error: {}, record offset:{}", logicError.getMessage(), record.offset());
            ack.acknowledge();
        }

    }
}
