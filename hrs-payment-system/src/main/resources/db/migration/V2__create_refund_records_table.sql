CREATE TABLE refund_records (
    id                          VARCHAR(36)   PRIMARY KEY,
    payment_transaction_id      VARCHAR(36)   NOT NULL
                                REFERENCES payment_transactions(id),
    reservation_id              VARCHAR(36)   NOT NULL,
    customer_id                 VARCHAR(36)   NOT NULL,
    refund_amount               NUMERIC(10,2) NOT NULL,
    original_amount             NUMERIC(10,2) NOT NULL,
    currency                    VARCHAR(3)    NOT NULL DEFAULT 'USD',
    refund_type                 VARCHAR(10)   NOT NULL DEFAULT 'FULL',
    refund_reason               VARCHAR(255)  NOT NULL,
    status                      VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    gateway_refund_id           VARCHAR(255),
    estimated_refund_days       INTEGER       DEFAULT 5,
    processed_at                TIMESTAMP,
    created_at                  TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refund_payment_id
    ON refund_records(payment_transaction_id);
CREATE INDEX idx_refund_reservation_id
    ON refund_records(reservation_id);