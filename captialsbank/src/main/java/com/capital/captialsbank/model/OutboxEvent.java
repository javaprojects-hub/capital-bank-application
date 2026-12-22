package com.capital.captialsbank.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "outbox_events",
         indexes = {
                 @Index(columnList = "id", name = "idx_outbox_id"),
                 @Index(columnList = "status,next_retry_at,lease_until,id",
                         name = "idx_outbox_dispatch")
         })
@Getter
@Setter
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    private String aggregateType;

    private String aggregateId;

    private String eventType;

    /* Kafka routing metadata: topic and partition key are persisted for replay. */
    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private String partitionKey;

    @Column(nullable = false)
    private Integer eventVersion = 1;

    @Column(columnDefinition = "json")
    private String payload;

    private String status;

    @Column(nullable = false)
    private Integer retryCount = 0;
    
    private LocalDateTime nextRetryAt;

   private String lockedBy;

   private LocalDateTime leaseUntil;
  
   private String lastError;

  private LocalDateTime createdAt;

  private LocalDateTime publishedAt;

}
