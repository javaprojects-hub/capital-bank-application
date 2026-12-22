package com.capital.captialsbank.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.capital.captialsbank.dtos.OutboxMessage;
import com.capital.captialsbank.model.OutboxEvent;
import com.capital.captialsbank.repository.OutboxRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final OutboxRepository repository;

    private final String instanceId =
        UUID.randomUUID().toString();

    /* MARKED: Stable per-process lease owner used to prevent another relay from finalizing it. */
    public String getInstanceId() {
        return instanceId;
    }

    @Transactional
    public List<OutboxMessage> claimBatch(int batchSize) {
        if (batchSize < 1 || batchSize > 500) {
            throw new IllegalArgumentException(
                    "batchSize must be between 1 and 500");
        }

        List<OutboxEvent> events =
            repository.claimAvailableEvents(batchSize);

        LocalDateTime now = LocalDateTime.now();

        for (OutboxEvent event : events) {

            event.setStatus("PROCESSING");
            if (event.getRetryCount() == null) {
                event.setRetryCount(0);
            }

            event.setLockedBy(instanceId);

            event.setLeaseUntil(
                now.plusMinutes(2)
            );
        }

        repository.saveAll(events);

        return events.stream()
            .map(event -> new OutboxMessage(
                event.getId(),
                event.getEventId(),
                event.getAggregateId(),
                event.getTopic(),
                event.getPartitionKey(),
                event.getEventVersion(),
                event.getPayload()
            ))
            .toList();
    }

}