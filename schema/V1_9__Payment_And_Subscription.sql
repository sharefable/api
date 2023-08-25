CREATE TABLE fable_tour_app.subscriptions
(
    id                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    created_at         TIMESTAMP   NOT NULL,
    updated_at         TIMESTAMP   NOT NULL,
    org_id             BIGINT      NOT NULL,
    payment_plan       VARCHAR(50) NOT NULL,
    trial_over_on      TIMESTAMP   NOT NULL,
    paid_by_user       BIGINT      NOT NULL,
    cb_subscription_id VARCHAR(255),
    info               JSON,

    CONSTRAINT FK_org_id FOREIGN KEY (org_id) REFERENCES org (id)
);
CREATE INDEX IDX_subscriptions_org_id ON fable_tour_app.subscriptions (org_id);
