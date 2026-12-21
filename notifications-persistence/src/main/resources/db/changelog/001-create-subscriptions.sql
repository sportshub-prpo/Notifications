--liquibase formatted sql

--changeset rok:001-create-subscriptions
CREATE TABLE subscriptions (
    id          UUID         PRIMARY KEY,
    user_id     UUID         NOT NULL,
    target_type VARCHAR(32)  NOT NULL,
    target_id   VARCHAR(100) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT unique_subscriptions_user_target UNIQUE (user_id, target_type, target_id)
);

CREATE INDEX idx_subscriptions_user_created ON subscriptions (user_id, created_at, id);
CREATE INDEX idx_subscriptions_target ON subscriptions (target_type, target_id);

--rollback DROP TABLE IF EXISTS subscriptions;
