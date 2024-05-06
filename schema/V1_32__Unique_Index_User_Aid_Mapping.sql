DROP INDEX IDX_UNQ_tour_id_aid_email ON fable_tour_app.analytics_user_aid_mapping;
CREATE UNIQUE INDEX  IDX_UNQ_tour_id_aid_email_ymd ON fable_tour_app.analytics_user_aid_mapping (tour_id, aid, email, date_ymd);
