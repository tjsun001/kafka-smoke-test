package com.thurman.smokeTest;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic outboxEventsTestTopic() {
        return TopicBuilder.name("outbox.events.test")
                .partitions(1)
                .replicas(3)   // if this errors, we’ll change to 1
                .build();
    }
}

