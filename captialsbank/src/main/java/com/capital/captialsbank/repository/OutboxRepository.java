package com.capital.captialsbank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;

import com.capital.captialsbank.model.OutboxEvent;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

@Query(value = """
        SELECT *
        FROM outbox_events
        WHERE
            (
                status = 'NEW'
                OR (
                    status = 'PROCESSING'
                    AND lease_until < CURRENT_TIMESTAMP
                )
            )
            AND (
                next_retry_at IS NULL
                OR next_retry_at <= CURRENT_TIMESTAMP
            )
        ORDER BY id
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEvent> claimAvailableEvents(@Param("batchSize") int batchSize);

    /* MARKED: Used by the relay to publish only events owned by the claiming instance. */
    @Modifying
    @Query("""
            UPDATE OutboxEvent e
            SET e.status = 'PUBLISHED',
                e.publishedAt = CURRENT_TIMESTAMP,
                e.lockedBy = null,
                e.leaseUntil = null,
                e.lastError = null
            WHERE e.id = :id
              AND e.status = 'PROCESSING'
              AND e.lockedBy = :instanceId
            """)
    int markPublished(@Param("id") Long id,
                      @Param("instanceId") String instanceId);
}
