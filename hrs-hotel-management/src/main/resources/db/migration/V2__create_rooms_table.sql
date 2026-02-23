CREATE TABLE rooms (
    id              VARCHAR(36)    PRIMARY KEY,
    hotel_id        VARCHAR(36)    NOT NULL REFERENCES hotels(id),
    room_number     VARCHAR(20)    NOT NULL,
    room_type       VARCHAR(50)    NOT NULL,
    floor           INTEGER,
    capacity        INTEGER        NOT NULL DEFAULT 2,
    price_per_night NUMERIC(10,2)  NOT NULL,
    currency        VARCHAR(3)     NOT NULL DEFAULT 'USD',
    description     TEXT,
    status          VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE',
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP      NOT NULL DEFAULT NOW(),

    UNIQUE(hotel_id, room_number)
);

CREATE INDEX idx_rooms_hotel_id   ON rooms(hotel_id);
CREATE INDEX idx_rooms_room_type  ON rooms(room_type);
CREATE INDEX idx_rooms_status     ON rooms(status);