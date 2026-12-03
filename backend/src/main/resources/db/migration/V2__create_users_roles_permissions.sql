-- Users, roles and permissions.
-- Roles and permissions are data, not code, so new roles can be added without code changes.

CREATE TABLE permission (
    id           BIGSERIAL    PRIMARY KEY,
    name         VARCHAR(60)  NOT NULL,
    description  VARCHAR(255),
    CONSTRAINT uk_permission_name UNIQUE (name)
);

CREATE TABLE role (
    id           BIGSERIAL    PRIMARY KEY,
    name         VARCHAR(40)  NOT NULL,
    description  VARCHAR(255),
    CONSTRAINT uk_role_name UNIQUE (name)
);

CREATE TABLE role_permission (
    role_id        BIGINT NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    permission_id  BIGINT NOT NULL REFERENCES permission (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- "user" is a reserved word in PostgreSQL, so the table is called app_user.
CREATE TABLE app_user (
    id             BIGSERIAL    PRIMARY KEY,
    club_id        BIGINT       NOT NULL REFERENCES club (id),
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    first_name     VARCHAR(80)  NOT NULL,
    last_name      VARCHAR(80)  NOT NULL,
    enabled        BOOLEAN      NOT NULL DEFAULT TRUE,
    last_login_at  TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- Emails are stored in lower case, so this check is case-insensitive in practice.
    CONSTRAINT uk_app_user_email UNIQUE (email),
    CONSTRAINT ck_app_user_email_lowercase CHECK (email = lower(email))
);

CREATE INDEX ix_app_user_club_id ON app_user (club_id);

CREATE TABLE user_role (
    user_id  BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_id  BIGINT NOT NULL REFERENCES role (id),
    PRIMARY KEY (user_id, role_id)
);

-- Starting permissions
INSERT INTO permission (name, description) VALUES
    ('CLUB_READ',      'View club information'),
    ('CLUB_MANAGE',    'Edit club settings'),
    ('USER_MANAGE',    'Create and manage user accounts'),
    ('TEAM_READ',      'View teams and squads'),
    ('TEAM_MANAGE',    'Create and manage teams and staff assignments'),
    ('PLAYER_READ',    'View player profiles'),
    ('PLAYER_MANAGE',  'Create and edit player profiles'),
    ('TRAINING_READ',  'View training sessions'),
    ('TRAINING_MANAGE','Plan training sessions and record attendance'),
    ('MATCH_READ',     'View matches and convocations'),
    ('MATCH_MANAGE',   'Create matches, convocations and reports'),
    ('MEDICAL_READ',   'View detailed medical records'),
    ('MEDICAL_MANAGE', 'Record injuries, rehabilitation and clearances');

-- Starting roles (more roles from the spec can be added later as new rows)
INSERT INTO role (name, description) VALUES
    ('ADMIN',    'Club administrator: full access to the club'),
    ('COACH',    'Coach: manages assigned teams, training and matches'),
    ('MEDICAL',  'Medical staff: manages restricted medical information'),
    ('PLAYER',   'Player: sees own profile, schedule and convocations'),
    ('GUARDIAN', 'Parent or guardian: sees only their own children');

-- ADMIN gets everything except detailed medical records (privacy by default)
INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission p
WHERE r.name = 'ADMIN' AND p.name NOT IN ('MEDICAL_READ', 'MEDICAL_MANAGE');

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission p
WHERE r.name = 'COACH'
  AND p.name IN ('CLUB_READ', 'TEAM_READ', 'PLAYER_READ', 'TRAINING_READ', 'TRAINING_MANAGE', 'MATCH_READ', 'MATCH_MANAGE');

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission p
WHERE r.name = 'MEDICAL'
  AND p.name IN ('CLUB_READ', 'TEAM_READ', 'PLAYER_READ', 'MEDICAL_READ', 'MEDICAL_MANAGE');

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission p
WHERE r.name IN ('PLAYER', 'GUARDIAN')
  AND p.name IN ('CLUB_READ', 'TRAINING_READ', 'MATCH_READ');
