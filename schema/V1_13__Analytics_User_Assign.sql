CREATE TABLE fable_tour_app.analytics_tour_user_assign
(
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_at          TIMESTAMP    NOT NULL,
    updated_at          TIMESTAMP    NOT NULL,
    aid                 VARCHAR(50)  NOT NULL,
    sid                 VARCHAR(50)  NOT NULL,
    user_email          VARCHAR(50)  NOT NULL
);

CREATE INDEX IDX_aid ON fable_tour_app.analytics_tour_user_assign (aid);
CREATE INDEX IDX_user_email ON fable_tour_app.analytics_tour_user_assign (user_email);