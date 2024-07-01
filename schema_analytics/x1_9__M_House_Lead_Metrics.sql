/*
CREATE TABLE al.d_house_lead
(
  id                        BIGSERIAL PRIMARY KEY,
  created_at                TIMESTAMP    NOT NULL DEFAULT now(),
  updated_at                TIMESTAMP    NOT NULL DEFAULT now(),
  enc_entity_id             BIGINT       NOT NULL,
  pk_val                    VARCHAR(255) NOT NULL,
  pk_field                  VARCHAR(255) NOT NULL,
  aid                       VARCHAR(255) NOT NULL,
  session_created           INT          NOT NULL DEFAULT 1,
  time_spent_sec            INT          NOT NULL DEFAULT 0,
  last_interacted_at        TIMESTAMP    NOT NULL DEFAULT now(),
  last_metric_calculated_at TIMESTAMP    NOT NULL DEFAULT '2023-01-01 00:00:00',
  completion_percentage     INT          NOT NULL DEFAULT 0,
  cta_click_rate            INT          NOT NULL DEFAULT 0,
  metric_inited             bool         NOT NULL default false,
  info                      JSONB,

  CONSTRAINT unique_enc_owner_id_pk_val_aid UNIQUE (enc_entity_id, pk_val, aid)
);


*/

CREATE OR REPLACE FUNCTION update_house_lead_metrics(low_wm TIMESTAMP, high_wm TIMESTAMP)
  RETURNS VOID AS
$$
BEGIN
  WITH active_lead AS (SELECT *
                       FROM al.d_house_lead
                       WHERE last_interacted_at >= low_wm
                         AND last_interacted_at < high_wm),
       session_data AS (SELECT aid, enc_entity_id, COUNT(DISTINCT sid) AS sessions_created
                        FROM al.activity
                        WHERE event = 'demo_opened'
                          AND aid IN (SELECT aid FROM active_lead)
                          AND enc_entity_id IN (SELECT enc_entity_id FROM active_lead)
                        GROUP BY aid, enc_entity_id),
       time_spent_data AS (
         -- we first find out how the latest data for each session and then sum up the time spent in each session
         -- then we sum up time spent across all sessions
         SELECT aid, enc_entity_id, SUM(max_metric1) AS time_spent_sec
         FROM (SELECT aid, enc_entity_id, sid, SUM(max_metric1) AS max_metric1
               FROM (SELECT aid, enc_entity_id, sid, target_id, MAX(metric1) AS max_metric1
                     FROM al.activity_dt
                     WHERE event = 'time_spent_in_ann'
                       AND aid IN (SELECT aid FROM active_lead)
                       AND enc_entity_id IN (SELECT enc_entity_id FROM active_lead)
                     GROUP BY aid, enc_entity_id, sid, target_id) AS max_metric_per_target
               GROUP BY aid, enc_entity_id, sid) AS max_metric_per_session
         GROUP BY aid, enc_entity_id),
       completion_data AS (
         -- we first find out how the latest data for each session and then find the maximum completion percentage in each session
         -- then we find the maximum completion percentage across all sessions
         SELECT aid, enc_entity_id, MAX(max_metric1) AS completion_percentage
         FROM (SELECT aid, enc_entity_id, sid, MAX(metric1) AS max_metric1
               FROM al.activity_dt
               WHERE event = 'completion'
                 AND aid IN (SELECT aid FROM active_lead)
                 AND enc_entity_id IN (SELECT enc_entity_id FROM active_lead)
               GROUP BY aid, enc_entity_id, sid) AS max_metric_per_session
         GROUP BY aid, enc_entity_id),
       cta_click_data AS (SELECT aid,
                                 enc_entity_id,
                                 MAX(CASE WHEN event = 'cta_clicked' THEN 1 ELSE 0 END) AS cta_click_rate
                          FROM al.activity
                          WHERE event = 'cta_clicked'
                            AND aid IN (SELECT aid FROM active_lead)
                            AND enc_entity_id IN (SELECT enc_entity_id FROM active_lead)
                          GROUP BY aid, enc_entity_id)
  UPDATE al.d_house_lead
  SET session_created       = COALESCE(sd.sessions_created, 0),
      time_spent_sec        = COALESCE(tsd.time_spent_sec, 0),
      completion_percentage = COALESCE(cd.completion_percentage, 0),
      cta_click_rate        = COALESCE(ccd.cta_click_rate, 0),
      metric_inited         = true
  FROM al.d_house_lead hl
         LEFT JOIN session_data sd
                   ON hl.aid = sd.aid AND hl.enc_entity_id = sd.enc_entity_id
         LEFT JOIN time_spent_data tsd
                   ON hl.aid = tsd.aid AND hl.enc_entity_id = tsd.enc_entity_id
         LEFT JOIN completion_data cd
                   ON hl.aid = cd.aid AND hl.enc_entity_id = cd.enc_entity_id
         LEFT JOIN cta_click_data ccd
                   ON hl.aid = ccd.aid AND hl.enc_entity_id = ccd.enc_entity_id;
END;
$$ LANGUAGE plpgsql;


/*
  Usage from job:
  SELECT * FROM update_house_lead_metrics('2024-06-30 19:14:47', '2024-06-30 23:45:28');
 */
