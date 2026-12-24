-- Données de démonstration : interactions (développement uniquement)
SET search_path TO interactions;

INSERT INTO lesson_progress (user_id, lesson_id, chapter_id, last_position_seconds, watched_seconds, is_completed, last_viewed_at) VALUES
    (2, 1, 1, 332, 332, FALSE, '2026-12-09 19:30+01'),
    (2, 2, 3, 564, 564, TRUE,  '2026-12-08 18:00+01');

INSERT INTO lesson_view (lesson_id, user_id, viewed_at) VALUES
    (1, 2, '2026-12-09 19:00+01'),
    (1, 3, '2026-12-07 10:30+01'),
    (1, NULL, '2026-12-07 12:00+01'),
    (2, 2, '2026-12-08 18:00+01'),
    (3, 3, '2026-12-08 08:00+01');

INSERT INTO lesson_like (user_id, lesson_id) VALUES (2, 1), (3, 1);
INSERT INTO watch_later (user_id, lesson_id) VALUES (2, 4), (2, 3), (2, 6);

INSERT INTO comment (id, lesson_id, user_id, body, status, created_at) VALUES
    (1, 1, 2, 'L''exemple avec 3, 4 et 5 m''a aidée !',   'publie', '2026-12-07 10:00+01'),
    (2, 1, 3, 'Merci pour la méthode étape par étape.',   'publie', '2026-12-07 11:00+01');

SELECT setval(pg_get_serial_sequence('interactions.comment', 'id'), (SELECT MAX(id) FROM comment));
