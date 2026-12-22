package com.capital.captialsbank.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.capital.captialsbank.model.OutboxEvent;
import com.capital.captialsbank.repository.OutboxRepository;

import lombok.RequiredArgsConstructor;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OutboxUpdateService {

    private final OutboxRepository repository;

    @Transactional
    public boolean scheduleRetry(
            Long id,
            String instanceId,
            String error) {

        OutboxEvent event =
            repository.findById(id)
                .orElseThrow();

        if (!"PROCESSING".equals(event.getStatus())
                || !instanceId.equals(event.getLockedBy())) {
            return false;
        }

        int retries = (event.getRetryCount() == null ? 0 : event.getRetryCount()) + 1;

        event.setRetryCount(retries);
        event.setLastError(error);

        event.setLockedBy(null);
        event.setLeaseUntil(null);

        if (retries >= 10) {

            event.setStatus("FAILED");

        } else {
            event.setStatus("NEW");
            /* MARKED: Jitter prevents retry storms across multiple service instances. */
            Duration delay = calculateRetryDelay(retries - 1);
            long jitterMillis = ThreadLocalRandom.current()
                    .nextLong(0, Math.max(1, delay.toMillis() / 5));
            event.setNextRetryAt(
                LocalDateTime.now().plus(
                    delay
                ).plusNanos(jitterMillis * 1_000_000)
            );
        }

        repository.save(event);
        return "FAILED".equals(event.getStatus());
    }

    @Transactional
    public boolean markPublished(Long id, String instanceId) {
        return repository.markPublished(id, instanceId) == 1;
    }

    private Duration calculateRetryDelay(int retryCount) {
        long delaySeconds = Math.min(
                5L * (1L << Math.min(retryCount, 10)),
                3600L);
        return Duration.ofSeconds(delaySeconds);
    }
}
