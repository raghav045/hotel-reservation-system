CREATE TABLE reservation_items (
    id              VARCHAR(36)   PRIMARY KEY,
    reservation_id  VARCHAR(36)   NOT NULL
                    REFERENCES reservations(id),
    room_id         VARCHAR(36)   NOT NULL,
    room_number     VARCHAR(20)   NOT NULL,
    room_type       VARCHAR(50)   NOT NULL,
    price_per_night NUMERIC(10,2) NOT NULL,
    total_amount    NUMERIC(10,2) NOT NULL,
    currency        VARCHAR(3)    NOT NULL DEFAULT 'USD',
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reservation_items_reservation_id
    ON reservation_items(reservation_id);