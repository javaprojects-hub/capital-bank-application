package com.capital.captialsbank.dtos;

public record OutboxMessage(
    Long id,
    String eventId,
    String aggregateId,
    String topic,
    String partitionKey,
    Integer eventVersion,
    String payload
) {}
