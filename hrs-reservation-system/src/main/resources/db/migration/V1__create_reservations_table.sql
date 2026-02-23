CREATE TABLE reservations (
    id                  VARCHAR(36)   PRIMARY KEY,
    customer_id         VARCHAR(36)   NOT NULL,
    hotel_id            VARCHAR(36)   NOT NULL,
    room_id             VARCHAR(36)   NOT NULL,
    booking_reference   VARCHAR(20)   NOT NULL UNIQUE,
    status              VARCHAR(30)   NOT NULL DEFAULT 'DRAFT',

    -- Guest snapshot at booking time
    guest_first_name    VARCHAR(100)  NOT NULL,
    guest_last_name     VARCHAR(100)  NOT NULL,
    guest_email         VARCHAR(255)  NOT NULL,
    guest_phone         VARCHAR(20),

    check_in_date       DATE          NOT NULL,
    check_out_date      DATE          NOT NULL,
    number_of_nights    INTEGER       NOT NULL,
    number_of_guests    INTEGER       NOT NULL DEFAULT 1,

    total_amount        NUMERIC(10,2) NOT NULL,
    currency            VARCHAR(3)    NOT NULL DEFAULT 'INR',
    special_requests    TEXT,

    payment_transaction_id VARCHAR(36),
    cancellation_reason    VARCHAR(255),

    created_at          TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reservations_customer_id ON reservations(customer_id);
CREATE INDEX idx_reservations_hotel_id    ON reservations(hotel_id);
CREATE INDEX idx_reservations_status      ON reservations(status);
CREATE INDEX idx_reservations_booking_ref ON reservations(booking_reference);
CREATE INDEX idx_reservations_checkin     ON reservations(check_in_date);