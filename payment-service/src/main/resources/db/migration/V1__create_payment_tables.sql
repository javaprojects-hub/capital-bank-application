
CREATE TABLE payments (

    id BIGSERIAL PRIMARY KEY,

    payment_reference_id VARCHAR(50) NOT NULL UNIQUE,

    customer_id VARCHAR(50) NOT NULL,

    merchant_id VARCHAR(50) NOT NULL,

    total_amount NUMERIC(19, 2) NOT NULL,

    currency VARCHAR(3) NOT NULL,

    status VARCHAR(30) NOT NULL,

    description VARCHAR(255),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_payment_amount
        CHECK (total_amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (status IN (
            'CREATED',
            'PENDING',
            'PROCESSING',
            'SUCCESS',
            'COMPENSATING',
            'FAILED',
            'REQUIRES_REVIEW'
        ))
);

CREATE INDEX idx_payments_customer_id
    ON payments(customer_id);

CREATE INDEX idx_payments_merchant_id
    ON payments(merchant_id);

CREATE INDEX idx_payments_status
    ON payments(status);
