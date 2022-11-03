CREATE DATABASE IF NOT EXISTS fable_app;
USE fable_app;

-- ----------------------------------------------------------------------------
-- ----------------------------------------------------------------------------

CREATE TABLE project
(
    id            BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    created_at    TIMESTAMP       NOT NULL,
    updated_at    TIMESTAMP       NOT NULL,
    asset_ver     BIGINT UNSIGNED NOT NULL default 0,
    name          VARCHAR(255)    NOT NULL,
    display_name  TEXT            NOT NULL,
    thumbnail     TEXT,
    origin        TEXT            NOT NULL,
    title         TEXT            NOT NULL,
    root_asset_id BIGINT          NOT NULL
);

-- ----------------------------------------------------------------------------
-- ----------------------------------------------------------------------------

CREATE TABLE asset_mapping
(
    id              BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    project_id      BIGINT UNSIGNED,
    asset_path      TEXT         NOT NULL,
    url_origin      TEXT         NOT NULL,
    source_page     TEXT         NOT NULL,
    http_status     VARCHAR(100) NOT NULL,
    method          VARCHAR(50)  NOT NULL,
    content_type    VARCHAR(255),
    meta            JSON,
    endpoint_config JSON,

    CONSTRAINT FK_project FOREIGN KEY (project_id) REFERENCES project (id)
);

CREATE INDEX asset_mapping_id_active ON asset_mapping (project_id, updated_at);

