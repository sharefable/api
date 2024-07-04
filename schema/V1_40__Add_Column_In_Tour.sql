ALTER TABLE fable_tour_app.tour
    ADD entity_type INTEGER NOT NULL,
    ADD info JSON NULL;

CREATE INDEX IDX_org_deleted_entity ON fable_tour_app.tour (belongs_to_org, deleted, entity_type);

DROP INDEX IDX_org_deleted ON fable_tour_app.tour;