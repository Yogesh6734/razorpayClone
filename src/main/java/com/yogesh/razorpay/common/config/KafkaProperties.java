package com.yogesh.razorpay.common.config;

import com.yogesh.razorpay.common.enums.EventAggregateType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@ConfigurationProperties(prefix = "app.kafka")
@Configuration
@Getter
@Setter
public class KafkaProperties{

    private Map<String, String> topics = new HashMap<>();

    public String topicFor(EventAggregateType aggregateType){
        String topic = topics.get(aggregateType.name().toLowerCase());

        if(topic== null){
            throw new IllegalStateException("No kafka topic is configured for " +
                    "aggregate type: " + aggregateType.name());
        }

        return topic;
    }

}
