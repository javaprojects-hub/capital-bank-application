package com.capital.captialsbank.service;

import com.capital.captialsbank.dtos.OutboxMessage;
import com.capital.captialsbank.publisher.GenericKafkaEventPublisher;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OutboxDispatcher {

    private final OutboxClaimService claimService;
    private final OutboxUpdateService updateService;
    private final GenericKafkaEventPublisher<Object> kafkaPublisher;
    private final ObjectMapper objectMapper;

    @Value("${outbox.dispatch.batch-size:100}")
    private int batchSize;

    /* MARKED: Scheduled relay claims, publishes, acknowledges, and retries outbox rows. */
    @Scheduled(fixedDelayString = "${outbox.dispatch.fixed-delay-ms:1000}")
    public void dispatch() {
        
        List<OutboxMessage> events = claimService.claimBatch(batchSize);
        if (events.isEmpty()) {
            return;
        }

        for (OutboxMessage event : events) {
            try {
                JsonNode payload = objectMapper.readTree(event.payload());
                kafkaPublisher.publish(
                        event.topic(),
                        event.partitionKey(),
                        payload);

                if (!updateService.markPublished(
                        event.id(),
                        claimService.getInstanceId())) {
                    log.warn("Outbox event {} was not marked published",
                            event.eventId());
                }
            } catch (Exception ex) {
                log.error("Kafka dispatch failed for outbox event {}",
                        event.eventId(), ex);
                boolean terminalFailure = updateService.scheduleRetry(
                        event.id(),
                        claimService.getInstanceId(),
                        ex.getMessage());
                if (terminalFailure) {
                    try {
                        JsonNode payload = objectMapper.readTree(event.payload());
                        kafkaPublisher.publish(
                                event.topic() + ".DLT",
                                event.partitionKey(),
                                payload);
                    } catch (Exception dltEx) {
                        log.error("Failed to route outbox event {} to DLT",
                                event.eventId(), dltEx);
                    }
                }
            }
        }
    }
}
