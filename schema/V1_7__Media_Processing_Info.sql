CREATE TABLE fable_tour_app.media_processing_info
(
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_at          TIMESTAMP    NOT NULL,
    updated_at          TIMESTAMP    NOT NULL,
    qualified_file_path VARCHAR(255) NOT NULL UNIQUE,
    full_file_path      TEXT         NOT NULL,
    processing_status   INT          NOT NULL,
    retry_count         INT          NOT NULL,
    failure_reason      TEXT,
    postprocess_info    JSON
);
CREATE INDEX IDX_qualified_file_path ON fable_tour_app.media_processing_info (qualified_file_path);
