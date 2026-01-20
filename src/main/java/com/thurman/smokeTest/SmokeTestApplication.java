package com.thurman.smokeTest;

import java.time.Instant;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@EnableKafka
@SpringBootApplication
public class SmokeTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmokeTestApplication.class, args);
    }
}

@Component
class ProducerOnStart implements CommandLineRunner {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    ProducerOnStart(KafkaTemplate<String, String> kafkaTemplate,
                    @Value("${APP_TOPIC:outbox.events.test}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void run(String... args) {
        String msg = "hello-from-ecs-" + Instant.now();
        kafkaTemplate.send(topic, "key1", msg);
        System.out.println("Produced message to topic=" + topic + " value=" + msg);
    }
}

@Component
class ConsumerLogger {

    @KafkaListener(topics = "${APP_TOPIC:outbox.events.test}", groupId = "${APP_GROUP:msk-smoke-test-group}")
    public void onMessage(ConsumerRecord<String, String> rec) {
        System.out.println("Consumed: topic=" + rec.topic()
                + " partition=" + rec.partition()
                + " offset=" + rec.offset()
                + " key=" + rec.key()
                + " value=" + rec.value());
    }
}
