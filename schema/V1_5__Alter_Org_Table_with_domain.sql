ALTER TABLE fable_tour_app.org ADD COLUMN domain varchar(50) NOT NULL;
Create Index IDX_domain ON fable_tour_app.org (domain);