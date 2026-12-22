package com.capital.captialsbank.events;

import java.time.LocalDateTime;
import java.util.UUID;


public record AccountEventCreated(
       UUID eventId,
        String accountNumber,
        String accountType,
        LocalDateTime createdAt) {

}
