-- =====================================================================
-- V1: initial schema for the Code.Hub Skills and Certifications Platform
-- Sources: SRS v1.0, Use-Case Specification UC-08 v1.0,
--          Business Glossary v1.0, Software Architecture Document v1.0
-- Enum-like columns are VARCHAR + CHECK so values stay readable in SQL
-- and match the Java enums (@Enumerated(EnumType.STRING)).
-- =====================================================================

-- ---------------------------------------------------------------------
-- account package
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id                    BIGSERIAL    PRIMARY KEY,
    email                 VARCHAR(254) NOT NULL,
    password_hash         VARCHAR(100),                      -- NULL until the invitation is accepted (UC-03)
    full_name             VARCHAR(150) NOT NULL,
    role                  VARCHAR(20)  NOT NULL CHECK (role IN ('ADMINISTRATOR', 'TRAINER', 'LEARNER')),
    status                VARCHAR(20)  NOT NULL DEFAULT 'INVITED'
                                       CHECK (status IN ('INVITED', 'ACTIVE', 'DISABLED')),
    failed_login_attempts INTEGER      NOT NULL DEFAULT 0 CHECK (failed_login_attempts >= 0),
    locked_until          TIMESTAMPTZ,                       -- UC-01 3b: 15-minute lockout after 5 failures
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_users_active_has_password CHECK (status <> 'ACTIVE' OR password_hash IS NOT NULL)
);
-- Emails are unique regardless of case (UC-03 1a).
CREATE UNIQUE INDEX ux_users_email ON users (lower(email));

-- Single-use links for invitations (valid 7 days, UC-03) and password resets (valid 60 minutes, UC-02).
-- Only a SHA-256 hash of the token is stored, so a database leak does not expose usable links.
CREATE TABLE account_tokens (
    id          BIGSERIAL   PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type        VARCHAR(20) NOT NULL CHECK (type IN ('INVITATION', 'PASSWORD_RESET')),
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_account_tokens_user ON account_tokens (user_id);

-- ---------------------------------------------------------------------
-- profile package
-- ---------------------------------------------------------------------
CREATE TABLE programmes (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_programmes_name ON programmes (lower(name));

CREATE TABLE learner_profiles (
    id                      BIGSERIAL   PRIMARY KEY,
    user_id                 BIGINT      NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    professional_background TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Programmes are assigned by administrators only (UC-04 postcondition).
CREATE TABLE enrolments (
    id                 BIGSERIAL   PRIMARY KEY,
    learner_profile_id BIGINT      NOT NULL REFERENCES learner_profiles (id) ON DELETE CASCADE,
    programme_id       BIGINT      NOT NULL REFERENCES programmes (id),
    enrolled_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_enrolments_learner_programme UNIQUE (learner_profile_id, programme_id)
);
CREATE INDEX ix_enrolments_programme ON enrolments (programme_id);   -- admin filter by programme (UC-10)

-- ---------------------------------------------------------------------
-- skills package
-- ---------------------------------------------------------------------
CREATE TABLE skill_categories (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_skill_categories_name ON skill_categories (lower(name));

-- Skills in use are deactivated, never deleted (UC-05 2b): FKs below have no ON DELETE CASCADE.
CREATE TABLE skills (
    id          BIGSERIAL    PRIMARY KEY,
    category_id BIGINT       NOT NULL REFERENCES skill_categories (id),
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
-- No duplicate skill names inside the same category (UC-05 2a).
CREATE UNIQUE INDEX ux_skills_category_name ON skills (category_id, lower(name));

-- ---------------------------------------------------------------------
-- certification package: private file references (files live in object storage)
-- ---------------------------------------------------------------------
CREATE TABLE stored_files (
    id                BIGSERIAL    PRIMARY KEY,
    storage_key       VARCHAR(255) NOT NULL UNIQUE,
    original_filename VARCHAR(255) NOT NULL,
    content_type      VARCHAR(100) NOT NULL
                                   CHECK (content_type IN ('application/pdf', 'image/jpeg', 'image/png')),  -- NFR-08
    size_bytes        BIGINT       NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 10485760),         -- 10 MB
    uploaded_by       BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    uploaded_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- skills package: learner skills and evidence
-- ---------------------------------------------------------------------
CREATE TABLE learner_skills (
    id                  BIGSERIAL   PRIMARY KEY,
    learner_profile_id  BIGINT      NOT NULL REFERENCES learner_profiles (id) ON DELETE CASCADE,
    skill_id            BIGINT      NOT NULL REFERENCES skills (id),
    -- Self-declared and trainer-assessed levels are kept apart (brief: "clearly distinguish").
    self_declared_level VARCHAR(20) NOT NULL
                                    CHECK (self_declared_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    assessed_level      VARCHAR(20) CHECK (assessed_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    review_status       VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                    CHECK (review_status IN ('PENDING', 'REVIEWED', 'CHANGES_REQUIRED')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- A skill appears once per profile (UC-06 2a).
    CONSTRAINT ux_learner_skills_learner_skill UNIQUE (learner_profile_id, skill_id)
);
CREATE INDEX ix_learner_skills_skill ON learner_skills (skill_id, self_declared_level, assessed_level);  -- UC-10
CREATE INDEX ix_learner_skills_pending ON learner_skills (learner_profile_id) WHERE review_status = 'PENDING';

CREATE TABLE evidence (
    id               BIGSERIAL    PRIMARY KEY,
    learner_skill_id BIGINT       NOT NULL REFERENCES learner_skills (id) ON DELETE CASCADE,
    type             VARCHAR(20)  NOT NULL CHECK (type IN ('TRAINING', 'PROJECT', 'DOCUMENT')),
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    link_url         VARCHAR(2048),
    stored_file_id   BIGINT       REFERENCES stored_files (id),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_evidence_learner_skill ON evidence (learner_skill_id);

-- ---------------------------------------------------------------------
-- certification package: certification records
-- ---------------------------------------------------------------------
CREATE TABLE certifications (
    id                   BIGSERIAL     PRIMARY KEY,
    learner_profile_id   BIGINT        NOT NULL REFERENCES learner_profiles (id) ON DELETE CASCADE,
    title                VARCHAR(200)  NOT NULL,
    issuing_organisation VARCHAR(200)  NOT NULL,
    issue_date           DATE          NOT NULL,
    expiry_date          DATE,                                -- NULL = no expiry
    credential_id        VARCHAR(100),
    verification_url     VARCHAR(2048),
    certificate_file_id  BIGINT        REFERENCES stored_files (id),
    review_status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                                       CHECK (review_status IN ('PENDING', 'REVIEWED', 'CHANGES_REQUIRED')),
    created_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
    -- UC-08 A1: "Expiry date must be after the issue date".
    CONSTRAINT ck_certifications_expiry_after_issue CHECK (expiry_date IS NULL OR expiry_date > issue_date)
);
CREATE INDEX ix_certifications_learner ON certifications (learner_profile_id);
CREATE INDEX ix_certifications_expiry ON certifications (expiry_date);                   -- UC-10 valid/expiring/expired
CREATE INDEX ix_certifications_pending ON certifications (learner_profile_id) WHERE review_status = 'PENDING';

-- ---------------------------------------------------------------------
-- review package
-- ---------------------------------------------------------------------
-- Which learners each trainer may see and review (NFR-02).
CREATE TABLE trainer_assignments (
    id                 BIGSERIAL   PRIMARY KEY,
    trainer_id         BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    learner_profile_id BIGINT      NOT NULL REFERENCES learner_profiles (id) ON DELETE CASCADE,
    assigned_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ux_trainer_assignments UNIQUE (trainer_id, learner_profile_id)
);
CREATE INDEX ix_trainer_assignments_learner ON trainer_assignments (learner_profile_id);

-- Append-only audit trail of review decisions (NFR-10). Each review targets exactly one record.
CREATE TABLE reviews (
    id               BIGSERIAL   PRIMARY KEY,
    learner_skill_id BIGINT      REFERENCES learner_skills (id) ON DELETE CASCADE,
    certification_id BIGINT      REFERENCES certifications (id) ON DELETE CASCADE,
    reviewer_id      BIGINT      NOT NULL REFERENCES users (id),
    status           VARCHAR(20) NOT NULL CHECK (status IN ('REVIEWED', 'CHANGES_REQUIRED')),
    feedback         TEXT,
    assessed_level   VARCHAR(20) CHECK (assessed_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_reviews_one_target CHECK (num_nonnulls(learner_skill_id, certification_id) = 1),
    -- UC-09 3a: Changes Required needs feedback.
    CONSTRAINT ck_reviews_feedback_required
        CHECK (status <> 'CHANGES_REQUIRED' OR (feedback IS NOT NULL AND btrim(feedback) <> '')),
    -- Assessed proficiency applies to skills only.
    CONSTRAINT ck_reviews_assessed_level_skill_only CHECK (assessed_level IS NULL OR learner_skill_id IS NOT NULL)
);
CREATE INDEX ix_reviews_learner_skill ON reviews (learner_skill_id);
CREATE INDEX ix_reviews_certification ON reviews (certification_id);

-- ---------------------------------------------------------------------
-- notification package: in-platform notifications (UC-09 step 4)
-- The UI builds the translated message from the type + review (NFR-07).
-- ---------------------------------------------------------------------
CREATE TABLE notifications (
    id           BIGSERIAL   PRIMARY KEY,
    recipient_id BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type         VARCHAR(40) NOT NULL CHECK (type IN ('REVIEW_COMPLETED')),
    review_id    BIGINT      REFERENCES reviews (id) ON DELETE CASCADE,
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_notifications_unread ON notifications (recipient_id) WHERE read_at IS NULL;
