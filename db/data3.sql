-- step 3
INSERT INTO public.entities(
    name, abbreviation, associated_school, type, is_active, primary_color, secondary_color, tax_id)
VALUES ( 'Georgia State University Bleed Blue', 'GSU', 'Georgia State University', 2, true, 'blue', 'white', 'taxid');

INSERT INTO public.entities(
    name, abbreviation, associated_school, type, is_active, primary_color, secondary_color, tax_id)
VALUES ( 'Georgia State University Athletic Program', 'GSU', 'Georgia State University', 1, true, 'blue', 'white', 'taxid');


-- User 1: Riley Smith
INSERT INTO public.users(
    username, first_name, last_name, middle_name, email, phone, password, total_lifetime_coins, birthday, birth_year, created_at, updated_at, state, country, city, county, language, timezone, force_password_change, session_id)
VALUES ( 'riley10', 'Riley', 'Smith', NULL, 'riley10@example.com', '+1-555-206-9518', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',  1400, '1994-04-24', 1994, '2026-02-17 23:38:29', '2026-02-17 23:38:29', 'GA', 'USA', 'Atlanta', 'Fulton', 'en-US', 'America/New_York', FALSE, 'sess_9668');

-- User 2: Jordan Jones
INSERT INTO public.users(
    username, first_name, last_name, middle_name, email, phone, password, total_lifetime_coins, birthday, birth_year, created_at, updated_at, state, country, city, county, language, timezone, force_password_change, session_id)
VALUES ( 'jordan82', 'Jordan', 'Jones', NULL, 'jordan82@example.com', '+1-555-780-6103', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',  4840, '1986-06-01', 1986, '2025-08-05 23:38:29', '2025-08-05 23:38:29', 'WA', 'USA', 'Seattle', 'King', 'fr-FR', 'America/Los_Angeles', FALSE, 'sess_1504');

-- User 3: Alex Johnson
INSERT INTO public.users(
    username, first_name, last_name, middle_name, email, phone, password,  total_lifetime_coins, birthday, birth_year, created_at, updated_at, state, country, city, county, language, timezone, force_password_change, session_id)
VALUES ( 'alex44', 'Alex', 'Johnson', 'Blake', 'alex44@example.com', '+1-555-211-6712', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',  4972, '2001-04-20', 2001, '2025-07-21 23:38:29', '2025-07-21 23:38:29', 'IL', 'USA', 'Chicago', 'Cook', 'es-ES', 'America/Chicago', TRUE, 'sess_4560');

INSERT INTO public.users(
    username, first_name, last_name, middle_name, email, phone, password,  total_lifetime_coins, birthday, birth_year, created_at, updated_at, state, country, city, county, language, timezone, force_password_change, session_id)
VALUES ( 'tim44', 'Tim', 'Timmo', 'Blake', 'tim44@example.com', '+1-554-211-6712', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',  4972, '2001-04-20', 2001, '2025-07-21 23:38:29', '2025-07-21 23:38:29', 'IL', 'USA', 'Chicago', 'Cook', 'es-ES', 'America/Chicago', TRUE, 'sess_4560');





INSERT INTO public.sponsors(
    sponsor_id,name, type, contact_email, is_active)
VALUES ( 0,'NilApp', 'Default', 'n/a ', 'true');

-- TODO comment these out when go to production
INSERT INTO public.sponsors(
    name, type, contact_email, is_active)
VALUES ( 'Coke', 'Company', 'coke@coke.com', 'false');
INSERT INTO public.sponsors(
    name, type, contact_email, is_active)
VALUES ( 'Pepsi', 'Company', 'pepsi@pepsi.com', 'true');

INSERT INTO public.goals (
    goal_id,
    goal_types_id,
    achievement_id,
    goal,
    description,
    completed_date,
    goal_lock_date
)
VALUES (
           0,
           2,
           0,
           'General Community Pot',
           'Default permanent fund for ongoing step and coin contributions when no specific goal is active',
           '9999-12-31',
           '9999-12-31'
       )
    ON CONFLICT (goal_id) DO NOTHING;
-- TODO remove when in production
INSERT INTO public.goals(
    goal_types_id, achievement_id, goal, description, completed_date, goal_lock_date)
VALUES (1, 1, 'Raise 10k USD', 'Raise $10,000 for Track Team Travel', '9999-12-31', '9999-12-31');

INSERT INTO public.goal_instances(
    goal_id, entity_id, group_id, start_date, end_date, current_progress, is_active, is_complete)
VALUES (1, null, null, now(), '9999-12-12', 0, true, false);
