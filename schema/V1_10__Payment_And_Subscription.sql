CREATE TABLE fable_tour_app.subscriptions
(
    id                         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_at                 TIMESTAMP       NOT NULL,
    updated_at                 TIMESTAMP       NOT NULL,
    org_id                     BIGINT UNSIGNED NOT NULL,
    chosen_payment_plan        VARCHAR(100)    NOT NULL,
    chosen_payment_duration    VARCHAR(100)    NOT NULL,
    preferred_payment_plan     VARCHAR(10)     NOT NULL,
    preferred_payment_duration VARCHAR(10)     NOT NULL,
    cb_customer_id             VARCHAR(255)    NOT NULL,
    cb_subscription_id         VARCHAR(255)    NOT NULL,
    info                       JSON,

    CONSTRAINT FK_org_id FOREIGN KEY (org_id) REFERENCES org (id)
);
CREATE INDEX IDX_subscriptions_org_id ON fable_tour_app.subscriptions (org_id);

ALTER TABLE fable_tour_app.org
    ADD subs BOOLEAN DEFAULT FALSE;

