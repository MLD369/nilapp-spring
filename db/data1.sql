-- step 1

INSERT INTO public.achievement_types(
    achievement_type_id, type, meaning)
VALUES (1,'MILESTONE', 'Based on user stats (steps, coins, distance) App Preset');
INSERT INTO public.achievement_types(
    achievement_type_id, type, meaning)
	VALUES (2,'Goal', 'Tied to a Entity goal');
INSERT INTO public.achievement_types(
    achievement_type_id, type, meaning)
	VALUES (3,'SEASONAL', 'Limited‑time events');
INSERT INTO public.achievement_types(
    achievement_type_id, type, meaning)
	VALUES (4,'SPECIAL', 'Manual or rare achievements EX. 100 MILES ON GAMEDAYS');
INSERT INTO public.goal_types(
    goal_types_id,type, description)
VALUES (1,'App', 'App goal');
INSERT INTO public.goal_types(
    goal_types_id,type, description)
VALUES (2,'ENTITY', 'Entity goal');
INSERT INTO public.goal_types(
    goal_types_id,type, description)
VALUES (3,'GROUP', 'Group goal');
INSERT INTO public.goal_types(
    goal_types_id,type, description)
VALUES (4,'Event', 'Event goal');
-- // TODO make sure this works
INSERT INTO contribution_types (contribution_type_id, code, label, description)
VALUES
    (1, 'DAILY_STREAK_AD',    'Daily Streak Ad',                   'User viewed one of their 10 daily ads toward maintaining their streak'),
    (2, 'SURVEY',             'Survey',                            'User completed a sponsored survey and earned NIL coins'),
    (3, 'INSTANT_SAVER',      'Instant Streak Saver',              'User watched a rewarded ad to immediately restore a broken streak'),
    (4, 'REDEMPTION_START',   '7-Day Redemption Challenge Start',  'User started the 7-day redemption challenge to recover a frozen streak'),
    (5, 'REDEMPTION_END',     '7-Day Redemption Challenge End',    'User completed all 7 days of the redemption challenge'),
    (6, 'REDEMPTION_CLAIM',   '7-Day Redemption Challenge Claim',  'Daily ad claim completed by a user during an active 7-day redemption challenge'),
    (7, 'SHIELD_SAVER',       'Shield Streak Saver',               'User spent a Streak Shield and watched a short ad to protect their streak'),
    (8, 'BONUS_AD',           'Bonus Ad',                          'User viewed an extra ad after completing their 10 daily streak claims'),
    (9, 'SHIELD_REWARDED_AD', 'Shield Unlock Ad',                  'User watched a rewarded ad to claim an unlocked Streak Shield'),
    (10, 'CAMPAIGN_AD',       'Sponsored Campaign Ad',             'User viewed a sponsored campaign ad with custom sponsor rates or targeting')
    ON CONFLICT (contribution_type_id) DO NOTHING;


-- INSERT INTO public.affiliations(
--     name)
-- VALUES ( 'Sun Belt');
-- INSERT INTO public.affiliations(
--     name)
-- VALUES ( 'D1 Football');

