INSERT INTO fable_tour_app.settings (k, v)
VALUES ('DEFAULT_TOUR', '150,151');

ALTER TABLE fable_tour_app.tour
    ADD sample BOOLEAN DEFAULT FALSE;