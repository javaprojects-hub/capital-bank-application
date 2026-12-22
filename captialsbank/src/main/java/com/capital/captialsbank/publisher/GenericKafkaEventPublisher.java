package com.capital.captialsbank.publisher;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.SendResult;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Component
public class GenericKafkaEventPublisher<T> {

    private final KafkaTemplate<String, T> kafkaTemplate;

    public GenericKafkaEventPublisher(
            KafkaTemplate<String, T> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /* MARKED: Await broker acknowledgement so the outbox is completed only after delivery. */
    public SendResult<String, T> publish(
            String topic,
            String key,
            T event) {
        CompletableFuture<SendResult<String, T>> future =
                kafkaTemplate.send(topic, key, event);
        try {
            return future.get(30, TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException ex) {
            future.cancel(true);
            throw new java.util.concurrent.CompletionException(
                    "Kafka publish acknowledgement timed out", ex);
        } catch (Exception ex) {
            throw new java.util.concurrent.CompletionException(
                    "Kafka publish failed", ex);
        }
    }
}
