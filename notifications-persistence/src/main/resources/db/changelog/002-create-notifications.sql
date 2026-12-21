--liquibase formatted sql

--changeset rok:002-create-notifications
CREATE TABLE notifications (
    id           UUID         PRIMARY KEY,
    user_id      UUID         NOT NULL,
    type         VARCHAR(64)  NOT NULL,
    title        VARCHAR(255) NOT NULL,
    message      TEXT         NOT NULL,
    reference_id UUID,
    channel      VARCHAR(16)  NOT NULL,
    status       VARCHAR(16)  NOT NULL,
    retry_count  INTEGER      NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at, id);

--rollback DROP TABLE IF EXISTS notifications;