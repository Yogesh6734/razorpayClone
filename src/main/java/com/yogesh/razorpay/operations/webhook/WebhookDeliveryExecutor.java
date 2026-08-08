package com.yogesh.razorpay.operations.webhook;

import com.yogesh.razorpay.common.enums.WebhookEventStatus;
import com.yogesh.razorpay.operations.entity.WebhookEvent;
import com.yogesh.razorpay.operations.repository.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookDeliveryExecutor {

    private final WebhookEventRepository webhookEventRepository;
    private final WebhookRetryQueue retryQueue;
    private final RestClient restClient;
    private final WebhookDlqRecorder webhookDlqRecorder;

    private static final List<Duration> BACKOFF = List.of(
            Duration.ofMinutes(1),
            Duration.ofMinutes(5),
            Duration.ofMinutes(30),
            Duration.ofHours(2),
            Duration.ofHours(8),
            Duration.ofHours(24)
    );

    private static final int MAX_ATTEMPTS = 7;

    @Value("${app.webhook.delivery.signature-header:X-Razorpay-Signature}")
    private String signatureHeader;

    @Transactional
    public void deliver(UUID webhookEventId) {
        Optional<WebhookEvent> webhookEvent = webhookEventRepository.findById(webhookEventId);

        if(webhookEvent.isEmpty()) {
            log.warn("Webhook event not found: {}", webhookEventId);
            return;
        }

        WebhookEvent event = webhookEvent.get();

        if(event.getStatus() == WebhookEventStatus.DELIVERED || event.getStatus() == WebhookEventStatus.DEAD) {
            log.warn("Cannot deliver webhook event with status: {}", event.getStatus());
            return;
        }

        event.setAttempts(event.getAttempts()+1);
        event.setLastAttemptAt(LocalDateTime.now());

        try{

            log.info("Sending webhook eventId: {}, targetUrl: {}, attempt: {}", webhookEventId, event.getTargetUrl(), event.getAttempts());

            var response = restClient.post()
                     .uri(event.getTargetUrl())
                     .header(signatureHeader, event.getSignature())
                     .contentType(MediaType.APPLICATION_JSON)
                     .body(Map.of(
                             "event" , event.getEventType(),
                                "payload", event.getPayload()
                     )).retrieve()
                     .toBodilessEntity();

            int statusCode = response.getStatusCode().value();
            event.setLastResponseCode(statusCode);

            if(response.getStatusCode().is2xxSuccessful()){
                event.setStatus(WebhookEventStatus.DELIVERED);
                event.setDeliveredAt(LocalDateTime.now());
                webhookEventRepository.save(event);
                log.info("Successfully delivered webhook eventId: {}, targetUrl: {}", webhookEventId, event.getTargetUrl());
                return;
            }

            handleAttemptFailed(event, "HTTP" + statusCode);
        }catch (RestClientException e){
            event.setLastResponseBody(e.getMessage());
            log.error("Webhook delivery failed for eventId: {}, error: {}", webhookEventId, e.getMessage());
            handleAttemptFailed(event, e.getMessage());
        } catch (Exception e){
            log.error("Unexpected error while delivering webhook eventId: {}, error: {}", webhookEventId, e.getMessage());
        }


    }

    private void handleAttemptFailed(WebhookEvent event, String error) {

        event.setLastResponseBody(error.substring(0, Math.min(error.length(), 1000))); // Truncate to 1000 chars
        log.error("Webhook delivery attempt failed for eventId: {}, error: {}, attempts: {}", event.getId(), error, event.getAttempts());

        if(event.getAttempts()>= MAX_ATTEMPTS){
            event.setStatus(WebhookEventStatus.DEAD);
            webhookDlqRecorder.recordAfterAttemptsExhausted(event, error);
            return;
        }

        Duration backoff = BACKOFF.get(event.getAttempts()-1);
        LocalDateTime nextRetryAt = LocalDateTime.now().plus(backoff);

        event.setStatus(WebhookEventStatus.FAILED);
        event.setNextRetryAt(nextRetryAt);
        webhookEventRepository.save(event);

        retryQueue.enqueue(event.getId(), nextRetryAt);

        log.error("Handling attempt failed for webhook eventId: {}, next retry at: {}, with attempts: {}", event.getId(), nextRetryAt, event.getAttempts());
    }
}
