-- Shrnk initial schema.
-- Schema is owned exclusively by Flyway; JPA runs with ddl-auto=validate.

CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_user_email UNIQUE (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE link (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    short_code   VARCHAR(16)   NOT NULL,
    original_url VARCHAR(2048) NOT NULL,
    user_id      BIGINT        NULL,
    created_at   DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    -- Unique index on short_code: enforces uniqueness and powers redirect lookups.
    CONSTRAINT uk_link_short_code UNIQUE (short_code),
    CONSTRAINT fk_link_user FOREIGN KEY (user_id) REFERENCES app_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE click_event (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    link_id    BIGINT       NOT NULL,
    clicked_at DATETIME(6)  NOT NULL,
    referer    VARCHAR(512) NULL,
    user_agent VARCHAR(512) NULL,
    country    VARCHAR(64)  NULL,
    PRIMARY KEY (id),
    -- Explicit index on link_id for aggregation/lookup; also backs the FK.
    INDEX idx_click_event_link_id (link_id),
    CONSTRAINT fk_click_event_link FOREIGN KEY (link_id) REFERENCES link (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE click_stat (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    link_id     BIGINT NOT NULL,
    stat_date   DATE   NOT NULL,
    click_count BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    -- One aggregate row per (link, day). Leftmost link_id also backs the FK.
    CONSTRAINT uk_click_stat_link_date UNIQUE (link_id, stat_date),
    CONSTRAINT fk_click_stat_link FOREIGN KEY (link_id) REFERENCES link (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
