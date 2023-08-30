ALTER TABLE fable_tour_app.user
    ADD active BOOLEAN DEFAULT TRUE;

DROP INDEX IDX_org ON fable_tour_app.user;
CREATE INDEX IDX_org_active ON fable_tour_app.user (belongs_to_org, active);
