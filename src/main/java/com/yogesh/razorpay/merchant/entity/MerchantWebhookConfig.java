package com.yogesh.razorpay.merchant.entity;

import com.yogesh.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchant_webhook_config",
indexes = {
        @Index(name = "idx_webhook_merchant_id", columnList = "merchant_id, enabled"),
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchantWebhookConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false, length = 500)
    private String targetUrl;

    @Column(length = 500)
    private String webhookSecret;

    @Column(nullable = false)
    private Boolean enabled=true;

    @Column(length = 500)
    private  String eventTypes;


    public boolean isSubscribedToEvent(String eventType) {
        if (eventTypes == null || eventTypes.isEmpty()) {
            return true;
        }
        String[] events = eventTypes.split(",");
        for (String event : events) {
            String trimmed = event.trim();
            if (trimmed.equalsIgnoreCase(eventType) || trimmed.equalsIgnoreCase("ALL")) {
                return true;
            }
        }
        return false;
    }


}
