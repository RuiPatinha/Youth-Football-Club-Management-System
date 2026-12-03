-- First table: the club. Every main table will point to a club (club_id),
-- so supporting several clubs later does not need a big migration.
CREATE TABLE club (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    short_name    VARCHAR(50),
    email         VARCHAR(255),
    phone         VARCHAR(30),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_club_name UNIQUE (name)
);
