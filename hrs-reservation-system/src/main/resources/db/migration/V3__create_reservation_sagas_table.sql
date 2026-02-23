CREATE TABLE reservation_sagas (
    id              VARCHAR(36)   PRIMARY KEY,
    reservation_id  VARCHAR(36)   NOT NULL UNIQUE,
    current_step    VARCHAR(50)   NOT NULL,
    status          VARCHAR(20)   NOT NULL DEFAULT 'STARTED',
    saga_data       TEXT          NOT NULL,
    failure_reason  VARCHAR(500),
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_sagas_reservation_id ON reservation_sagas(reservation_id);
CREATE INDEX idx_sagas_status         ON reservation_sagas(status);