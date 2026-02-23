CREATE TABLE room_availability (
    id              VARCHAR(36)  PRIMARY KEY,
    room_id         VARCHAR(36)  NOT NULL REFERENCES rooms(id),
    hotel_id        VARCHAR(36)  NOT NULL REFERENCES hotels(id),
    date            DATE         NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    reservation_id  VARCHAR(36),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW(),

    UNIQUE(room_id, date)
);

CREATE INDEX idx_availability_room_id  ON room_availability(room_id);
CREATE INDEX idx_availability_hotel_id ON room_availability(hotel_id);
CREATE INDEX idx_availability_date     ON room_availability(date);
CREATE INDEX idx_availability_status   ON room_availability(status);