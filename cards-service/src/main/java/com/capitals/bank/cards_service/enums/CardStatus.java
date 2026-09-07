package com.capitals.bank.cards_service.enums;

public enum CardStatus {
    ACTIVE,
    BLOCKED,
    EXPIRED,
    HOTLISTED,     // Permanently blocked due to fraud
    INACTIVE,      // Newly issued, not yet activated
    CANCELLED,
    TEMPORARILY_BLOCKED,
    PENDING_ACTIVATION
}
