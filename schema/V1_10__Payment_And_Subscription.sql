CREATE TABLE fable_tour_app.subscriptions
(
    id                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_at         TIMESTAMP       NOT NULL,
    updated_at         TIMESTAMP       NOT NULL,
    org_id             BIGINT UNSIGNED NOT NULL,
    payment_plan_id    VARCHAR(100)    NOT NULL,
    payment_plan       VARCHAR(100)    NOT NULL,
    payment_interval   VARCHAR(100)    NOT NULL,
    cb_customer_id     VARCHAR(255)    NOT NULL,
    cb_subscription_id VARCHAR(255)    NOT NULL,
    trial_ends_on      TIMESTAMP,
    trial_started_on   TIMESTAMP,
    is_in_trial        BOOLEAN,
    info               JSON,

    CONSTRAINT FK_org_id FOREIGN KEY (org_id) REFERENCES org (id)
);
CREATE INDEX IDX_subscriptions_org_id ON fable_tour_app.subscriptions (org_id);

ALTER TABLE fable_tour_app.org
    ADD subs_status VARCHAR(20) DEFAULT 'NOT_CREATED';


