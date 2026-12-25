ALTER TABLE payments
    ADD COLUMN payment_method VARCHAR(30);

ALTER TABLE payments
    ADD CONSTRAINT chk_payment_method
    CHECK (
        payment_method IS NULL
        OR payment_method IN (
            'CREDIT_CARD',
            'DEBIT_CARD',
            'NET_BANKING',
            'UPI',
            'WALLET',
            'CASH_ON_DELIVERY'
        )
    );
