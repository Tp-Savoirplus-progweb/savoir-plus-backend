-- Données de démonstration : catalogue (développement uniquement)
SET search_path TO catalogue, public;

INSERT INTO country (id, code, name, name_en) VALUES (1, 'CM', 'Cameroun', 'Cameroon');

INSERT INTO educational_system (id, country_id, name, name_en) VALUES
    (1, 1, 'Francophone', 'Francophone'),
    (2, 1, 'Anglophone',  'Anglophone');

INSERT INTO cycle (id, educational_system_id, name, name_en, position) VALUES
    (1, 1, 'Premier cycle', 'Lower secondary', 1),
    (2, 1, 'Second cycle',  'Upper secondary', 2);

INSERT INTO class (id, cycle_id, name, name_en, position) VALUES
    (1, 1, '3e', '3e (Grade 9)', 3),
    (2, 1, '4e', '4e (Grade 8)', 4);

INSERT INTO subject (id, name, name_en, color_hex) VALUES
    (1, 'Mathématiques',   'Mathematics',       '#C8B4FC'),
    (2, 'Physique-Chimie', 'Physics-Chemistry', '#5AAEEA'),
    (3, 'Français',        'French',            '#12B4A2');

INSERT INTO class_subject (class_id, subject_id) VALUES
    (2, 1), (2, 2), (2, 3),
    (1, 1), (1, 2), (1, 3);

INSERT INTO chapter (id, class_id, subject_id, title, position) VALUES
    (1, 2, 1, 'Triangles rectangles', 1),
    (2, 2, 1, 'Nombres rationnels', 2),
    (3, 2, 2, 'Électricité', 1),
    (4, 2, 3, 'La phrase', 1),
    (5, 2, 3, 'Grammaire', 2),
    (6, 1, 1, 'Proportionnalité', 1),
    (7, 1, 1, 'Calcul littéral', 2),
    (8, 1, 2, 'Matière', 1),
    (9, 1, 3, 'Argumentation', 1);

INSERT INTO lesson (id, chapter_id, title, description, duration_seconds, video_path, thumbnail_path, thumbnail_small_path, is_premium, status, position, view_count, created_by, published_at) VALUES
    (1,  1, 'Théorème de Pythagore',       'Calcule la longueur d''un côté d''un triangle rectangle à partir de deux côtés connus.', 768, 'videos/lesson-01.mp4', 'images/lesson-01.jpg', 'images/lesson-01-small.jpg', FALSE, 'publiee',  1, 3, 1, '2026-12-01 08:00+01'),
    (2,  3, 'Les circuits en série',       'Loi d''additivité des tensions et intensité dans un circuit en série.',               564, 'videos/lesson-02.mp4', 'images/lesson-02.jpg', 'images/lesson-02-small.jpg', FALSE, 'publiee',  1, 1, 1, '2026-12-02 08:00+01'),
    (3,  4, 'Identifier le groupe sujet',  'Repérer le sujet et le verbe dans une phrase simple.',                                 496, 'videos/lesson-03.mp4', 'images/lesson-03.jpg', 'images/lesson-03-small.jpg', FALSE, 'publiee',  1, 1, 1, '2026-12-02 09:00+01'),
    (4,  2, 'Calculer avec les fractions', 'Additionner et soustraire des fractions de dénominateurs différents.',                  692, 'videos/lesson-04.mp4', 'images/lesson-04.jpg', 'images/lesson-04-small.jpg', FALSE, 'publiee',  2, 0, 1, '2026-12-03 08:00+01'),
    (5,  3, 'Mesurer une tension',         'Utiliser un voltmètre pour mesurer une tension aux bornes d''un dipôle.',             465, 'videos/lesson-05.mp4', 'images/lesson-05.jpg', 'images/lesson-05-small.jpg', FALSE, 'publiee',  2, 0, 1, '2026-12-03 09:00+01'),
    (6,  5, 'Accorder le participe passé', 'Règles d''accord du participe passé avec être et avoir.',                             609, 'videos/lesson-06.mp4', 'images/lesson-06.jpg', 'images/lesson-06-small.jpg', FALSE, 'publiee',  1, 0, 1, '2026-12-04 08:00+01'),
    (7,  6, 'Démontrer avec Thalès',       'Appliquer le théorème de Thalès pour calculer une longueur.',                          540, 'videos/lesson-07.mp4', 'images/lesson-07.jpg', 'images/lesson-07-small.jpg', TRUE,  'publiee',  1, 0, 1, '2026-12-05 08:00+01'),
    (8,  8, 'Comprendre les ions',         'Qu''est-ce qu''un ion, cation ou anion.',                                               480, 'videos/lesson-08.mp4', 'images/lesson-08.jpg', 'images/lesson-08-small.jpg', FALSE, 'publiee',  1, 0, 1, '2026-12-05 09:00+01'),
    (9,  9, 'Construire un argument',      'Structurer une argumentation : thèse, arguments et exemples.',                          420, 'videos/lesson-09.mp4', 'images/lesson-09.jpg', 'images/lesson-09-small.jpg', FALSE, 'publiee',  1, 0, 1, '2026-12-06 08:00+01'),
    (10, 7, 'Résoudre une équation',       'Résoudre une équation du premier degré à une inconnue.',                                660, 'videos/lesson-10.mp4', 'images/lesson-10.jpg', 'images/lesson-10-small.jpg', TRUE,  'publiee',  2, 0, 1, '2026-12-06 09:00+01'),
    (11, 1, 'Le théorème en pratique',     'Un exercice guidé pour appliquer le théorème de Pythagore à un triangle rectangle.',   600, NULL,                   NULL,                   NULL,                       FALSE, 'brouillon', 2, 0, 1, NULL);

-- Synchronisation des séquences après insertions à identifiants explicites
SELECT setval(pg_get_serial_sequence('catalogue.country', 'id'), (SELECT MAX(id) FROM country));
SELECT setval(pg_get_serial_sequence('catalogue.educational_system', 'id'), (SELECT MAX(id) FROM educational_system));
SELECT setval(pg_get_serial_sequence('catalogue.cycle', 'id'), (SELECT MAX(id) FROM cycle));
SELECT setval(pg_get_serial_sequence('catalogue.class', 'id'), (SELECT MAX(id) FROM class));
SELECT setval(pg_get_serial_sequence('catalogue.subject', 'id'), (SELECT MAX(id) FROM subject));
SELECT setval(pg_get_serial_sequence('catalogue.chapter', 'id'), (SELECT MAX(id) FROM chapter));
SELECT setval(pg_get_serial_sequence('catalogue.lesson', 'id'), (SELECT MAX(id) FROM lesson));
