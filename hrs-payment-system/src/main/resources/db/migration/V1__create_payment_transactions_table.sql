CREATE TABLE payment_transactions (
    id                      VARCHAR(36)   PRIMARY KEY,
    payment_request_id      VARCHAR(36)   NOT NULL UNIQUE,
    reservation_id          VARCHAR(36)   NOT NULL,
    customer_id             VARCHAR(36)   NOT NULL,
    amount                  NUMERIC(10,2) NOT NULL,
    currency                VARCHAR(3)    NOT NULL DEFAULT 'USD',
    status                  VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    gateway_transaction_id  VARCHAR(255),
    gateway_provider        VARCHAR(50),
    card_last_four          VARCHAR(4),
    card_brand              VARCHAR(20),
    failure_code            VARCHAR(100),
    failure_message         VARCHAR(500),
    processed_at            TIMESTAMP,
    created_at              TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_reservation_id
    ON payment_transactions(reservation_id);
CREATE INDEX idx_payment_customer_id
    ON payment_transactions(customer_id);
CREATE INDEX idx_payment_status
    ON payment_transactions(status);
CREATE INDEX idx_payment_request_id
    ON payment_transactions(payment_request_id);