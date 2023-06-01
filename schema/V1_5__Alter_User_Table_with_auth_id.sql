ALTER TABLE fable_tour_app.user
    ADD COLUMN auth_id            VARCHAR(255),
    ADD COLUMN domain_blacklisted BOOL;

ALTER TABLE fable_tour_app.org
    ADD COLUMN domain varchar(50) NOT NULL;
CREATE INDEX IDX_domain ON fable_tour_app.org (domain);

ALTER TABLE fable_tour_app.screen
    ADD COLUMN type VARCHAR(25) DEFAULT 1 NOT NULL;
CREATE INDEX IDX_id ON fable_tour_app.screen (id);