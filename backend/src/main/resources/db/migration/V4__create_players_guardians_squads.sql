-- Players, their guardians (parents) and the squads they play in.
-- A player exists on their own; squad_member links them to a team for one season,
-- which keeps the history of where each player played.

CREATE TABLE player (
    id                   BIGSERIAL    PRIMARY KEY,
    club_id              BIGINT       NOT NULL REFERENCES club (id),
    first_name           VARCHAR(80)  NOT NULL,
    last_name            VARCHAR(80)  NOT NULL,
    date_of_birth        DATE         NOT NULL,
    position             VARCHAR(20),
    registration_number  VARCHAR(30),                -- federation number, if the player has one
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_player_club_registration UNIQUE (club_id, registration_number),
    CONSTRAINT ck_player_position CHECK (position IN ('GOALKEEPER', 'DEFENDER', 'MIDFIELDER', 'FORWARD'))
);

CREATE INDEX ix_player_club_name ON player (club_id, last_name, first_name);

CREATE TABLE guardian (
    id          BIGSERIAL    PRIMARY KEY,
    club_id     BIGINT       NOT NULL REFERENCES club (id),
    first_name  VARCHAR(80)  NOT NULL,
    last_name   VARCHAR(80)  NOT NULL,
    email       VARCHAR(255) NOT NULL,
    phone       VARCHAR(30),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- One guardian per email in a club, so brothers and sisters share the same guardian.
    CONSTRAINT uk_guardian_club_email UNIQUE (club_id, email),
    CONSTRAINT ck_guardian_email_lowercase CHECK (email = lower(email))
);

CREATE TABLE player_guardian (
    id            BIGSERIAL    PRIMARY KEY,
    player_id     BIGINT       NOT NULL REFERENCES player (id) ON DELETE CASCADE,
    guardian_id   BIGINT       NOT NULL REFERENCES guardian (id),
    relationship  VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_player_guardian UNIQUE (player_id, guardian_id),
    CONSTRAINT ck_player_guardian_relationship CHECK (relationship IN ('MOTHER', 'FATHER', 'GUARDIAN', 'OTHER'))
);

CREATE INDEX ix_player_guardian_guardian ON player_guardian (guardian_id);

CREATE TABLE squad_member (
    id          BIGSERIAL    PRIMARY KEY,
    team_id     BIGINT       NOT NULL REFERENCES team (id) ON DELETE CASCADE,
    player_id   BIGINT       NOT NULL REFERENCES player (id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_squad_member UNIQUE (team_id, player_id)
);

CREATE INDEX ix_squad_member_player ON squad_member (player_id);
