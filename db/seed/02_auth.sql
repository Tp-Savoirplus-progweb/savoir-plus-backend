-- Données de démonstration : comptes de test (développement uniquement)
-- admin : Admin2026!   élèves : Eleve2026!
SET search_path TO auth;

INSERT INTO app_user (id, full_name, email, password_hash, role, class_id, langue) VALUES
    (1, 'Administrateur Démo', 'admin@savoirplus.test',   '$2b$10$yub0S11vmpMdMn6a6ptLleAnvQz5gs3VvbekzHcdim1nJM.fnPk8m', 'admin', NULL, 'fr'),
    (2, 'Amina Njoya',         'eleve@savoirplus.test',   '$2b$10$sRnv9723YwPgojlZGSLoJOK0pJwq0Ghb.fIoA1gTw3OQclC7q2ugW', 'eleve', 2,    'fr'),
    (3, 'Junior Mbarga',       'junior@savoirplus.test',  '$2b$10$sRnv9723YwPgojlZGSLoJOK0pJwq0Ghb.fIoA1gTw3OQclC7q2ugW', 'eleve', 2,    'en')
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('auth.app_user', 'id'), (SELECT MAX(id) FROM app_user));
