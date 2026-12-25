package com.hybridpayment.payment.kafka;

import java.time.Instant;
import java.util.List;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hybridpayment.payment.entity.OutboxEvent;
import com.hybridpayment.payment.repository.OutboxRepository;

import lombok.RequiredArgsConstructor;



@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Scheduled(fixedDelay = 5000)
    public void publishEvents() {

      List<OutboxEvent> events = outboxRepository.findPendingEvents(Instant.now());

      for (OutboxEvent event : events) {
        
        try {

             kafkaTemplate.send("payment-events", 
                                 event.getAggregateId(), event.getPayload()).get();

            event.setStatus("PUBLISHED");
            event.setPublishedAt(Instant.now());
            outboxRepository.save(event);
        } catch (Exception e) {

            event.setAttempts(event.getAttempts() + 1);

                event.setNextAttemptAt(Instant.now().plusSeconds(30));

                outboxRepository.save(event);
        }

      }

    }
}
