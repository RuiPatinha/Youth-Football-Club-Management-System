-- Sporting structure: seasons, age groups, teams and the staff assigned to each team.

CREATE TABLE season (
    id          BIGSERIAL    PRIMARY KEY,
    club_id     BIGINT       NOT NULL REFERENCES club (id),
    name        VARCHAR(20)  NOT NULL,          -- for example 2026/27
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_season_club_name UNIQUE (club_id, name),
    CONSTRAINT ck_season_dates CHECK (start_date < end_date)
);

CREATE TABLE age_group (
    id          BIGSERIAL    PRIMARY KEY,
    club_id     BIGINT       NOT NULL REFERENCES club (id),
    name        VARCHAR(30)  NOT NULL,          -- for example U13 or Infantis
    max_age     INTEGER      NOT NULL,          -- players are under this age during the season
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_age_group_club_name UNIQUE (club_id, name),
    CONSTRAINT ck_age_group_max_age CHECK (max_age BETWEEN 4 AND 23)
);

CREATE TABLE team (
    id            BIGSERIAL    PRIMARY KEY,
    club_id       BIGINT       NOT NULL REFERENCES club (id),
    season_id     BIGINT       NOT NULL REFERENCES season (id),
    age_group_id  BIGINT       NOT NULL REFERENCES age_group (id),
    name          VARCHAR(60)  NOT NULL,        -- for example U13 A
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_team_season_name UNIQUE (season_id, name)
);

CREATE INDEX ix_team_club_season ON team (club_id, season_id);

-- Which staff member works with which team, and in which role.
CREATE TABLE team_staff (
    id          BIGSERIAL    PRIMARY KEY,
    team_id     BIGINT       NOT NULL REFERENCES team (id) ON DELETE CASCADE,
    user_id     BIGINT       NOT NULL REFERENCES app_user (id),
    staff_role  VARCHAR(30)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_team_staff UNIQUE (team_id, user_id, staff_role),
    CONSTRAINT ck_team_staff_role CHECK (staff_role IN ('HEAD_COACH', 'ASSISTANT_COACH', 'GOALKEEPER_COACH', 'TEAM_MANAGER'))
);

CREATE INDEX ix_team_staff_user ON team_staff (user_id);
