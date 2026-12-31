INSERT INTO abonnement.subscription_plan
    (code, name, description, price_fcfa, currency, duration_days, plan_type, benefits, is_active)
VALUES
    ('gratuit', 'Formule gratuite', 'Accès aux contenus gratuits du catalogue.', 0, 'FCFA', 36500, 'gratuit', 'Leçons gratuites uniquement', TRUE),
    ('mensuel', 'Abonnement mensuel', 'Accès complet pendant un mois.', 1000, 'FCFA', 30, 'mensuel', 'Toutes les leçons réservées aux abonnés', TRUE),
    ('annuel', 'Abonnement annuel', 'Accès complet pendant une année.', 10000, 'FCFA', 365, 'annuel', 'Toutes les leçons réservées aux abonnés', TRUE)
ON CONFLICT (code) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    price_fcfa = EXCLUDED.price_fcfa,
    currency = EXCLUDED.currency,
    duration_days = EXCLUDED.duration_days,
    plan_type = EXCLUDED.plan_type,
    benefits = EXCLUDED.benefits,
    is_active = EXCLUDED.is_active,
    updated_at = now();
