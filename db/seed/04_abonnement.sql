-- Données de démonstration : formules d'abonnement (développement uniquement)
SET search_path TO abonnement;

INSERT INTO subscription_plan (id, code, name, price_fcfa, duration_days) VALUES
    (1, 'mensuel', 'Abonnement mensuel', 1000, 30),
    (2, 'annuel',  'Abonnement annuel',  10000, 365);

SELECT setval(pg_get_serial_sequence('abonnement.subscription_plan', 'id'), (SELECT MAX(id) FROM subscription_plan));
