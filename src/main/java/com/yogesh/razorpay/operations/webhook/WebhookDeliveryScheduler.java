package com.yogesh.razorpay.operations.webhook;

import com.yogesh.razorpay.common.enums.WebhookEventStatus;
import com.yogesh.razorpay.operations.entity.WebhookEvent;
import com.yogesh.razorpay.operations.repository.WebhookEventRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDeliveryScheduler {

    private final WebhookRetryQueue retryQueue;
    private final WebhookEventRepository webhookEventRepository;
    @Value("${app.webhook.delivery.poll-batch-size:100}")
    private int batchSize;

    private ExecutorService virtualThreadExecutor;

    @PostConstruct
    void init(){
        virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }

    @PreDestroy
    void shutdown(){
        if(virtualThreadExecutor != null){
            virtualThreadExecutor.shutdown();
        }
    }

    private final WebhookDeliveryExecutor deliveryExecutor;

    @Scheduled(fixedDelay = 10000 )
    public void pollAndDeliver(){
        Set<UUID> due = retryQueue.pollDue(batchSize);
        if(due.isEmpty()){
            return;
        }

        for(UUID webhookEventId : due){

            virtualThreadExecutor.submit(
                    ()-> {
                        deliveryExecutor.deliver(webhookEventId);
                    }
            );
        }


    }

    @Scheduled(fixedDelay = 10000)
    public void reconcileFromDatabase(){

        LocalDateTime now = LocalDateTime.now();
        List<WebhookEvent> due = webhookEventRepository
                .findByStatusAndNextRetryAtBefore(WebhookEventStatus.PENDING, now);

        for(WebhookEvent event : due) {
            retryQueue.enqueueIfAbsent(event.getId(), event.getNextRetryAt());
        }
    }

}
