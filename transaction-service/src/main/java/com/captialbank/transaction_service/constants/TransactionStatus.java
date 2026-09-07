package com.captialbank.transaction_service.constants;

public enum TransactionStatus {
    PENDING,
    SUCCESS,
    FAILED,
    PAYMENT_IN_PROGRESS,
    COMPENSATED,
    COMPENSATION_IN_PROGRESS,
    COMPENSATION_FAILED,
    REFUND_IN_PROGRESS,
    REFUND_FAILED,
}
