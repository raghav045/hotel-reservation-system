CREATE TABLE hotels (
    id            VARCHAR(36)  PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    address       VARCHAR(500) NOT NULL,
    city          VARCHAR(100) NOT NULL,
    country       VARCHAR(100) NOT NULL,
    postal_code   VARCHAR(20),
    phone         VARCHAR(20),
    email         VARCHAR(255),
    star_rating   INTEGER CHECK (star_rating BETWEEN 1 AND 5),
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_hotels_city    ON hotels(city);
CREATE INDEX idx_hotels_status  ON hotels(status);