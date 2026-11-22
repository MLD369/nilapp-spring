
-- // TODO update the view to get the  entity or group name
CREATE OR REPLACE VIEW user_entity_stats_view AS
SELECT
    c.user_id,
    (ea->>'entityId')::BIGINT AS entity_id,
    to_char(c.created_at, 'YYYY-MM') AS month_label,
    to_char(c.created_at, 'YYYY') AS year_label,
    SUM(c.steps_contributed * ((ea->>'percentage')::NUMERIC / 100.0)) AS total_steps,
    SUM(c.coins_contributed * ((ea->>'percentage')::NUMERIC / 100.0)) AS total_coins,
    c.contribution_status_id,
    c.created_at
FROM contributions c
         CROSS JOIN LATERAL jsonb_array_elements(c.allocation_snapshot->'entityAllocations') ea
GROUP BY
    c.user_id,
    (ea->>'entityId'),
    month_label,
    year_label,
    c.contribution_status_id,
    c.created_at;
-- // TODO update the view to get the  entity or group name
CREATE OR REPLACE VIEW user_group_stats_view AS
SELECT
    c.user_id,
    (ga->>'groupId')::BIGINT AS group_id,
    to_char(c.created_at, 'YYYY-MM') AS month_label,
    to_char(c.created_at, 'YYYY') AS year_label,
    SUM(c.steps_contributed * ((ga->>'percentage')::NUMERIC / 100.0)) AS total_steps,
    SUM(c.coins_contributed * ((ga->>'percentage')::NUMERIC / 100.0)) AS total_coins,
    c.contribution_status_id,
    c.created_at
FROM contributions c
         CROSS JOIN LATERAL jsonb_array_elements(c.allocation_snapshot->'groupAllocations') ga
GROUP BY
    c.user_id,
    (ga->>'groupId'),
    month_label,
    year_label,
    c.contribution_status_id,
    c.created_at;

-- TODO remove when in production
INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 1, 10, 10, now(), 2, now());

INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 2, 5, 15, now(), 10, now());

INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 2, 1, 1, now(), 10, now());
INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 3, 3, 9, now(), 10, now());
INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 4, 2, 20, now(), 10, now());
INSERT INTO public.user_streaks(
    user_id, current_streak, longest_streak, last_completed_date, streak_shields, created_at)
VALUES ( 4, 1, 1, now(), 10, now());

ALTER TABLE users
    ADD gender VARCHAR(10) DEFAULT 'Unknown',
ADD CONSTRAINT chk_gender CHECK (gender IN ('Male', 'Female', 'Other', 'Unknown'));
