-- Extensions M7 pour gérer les formulaires complets et les paiements simulés.
ALTER TABLE abonnement.subscription_plan
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS currency VARCHAR(10) NOT NULL DEFAULT 'FCFA',
    ADD COLUMN IF NOT EXISTS plan_type VARCHAR(20) NOT NULL DEFAULT 'mensuel',
    ADD COLUMN IF NOT EXISTS benefits TEXT,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT now();

ALTER TABLE abonnement.subscription
    DROP CONSTRAINT IF EXISTS subscription_status_check,
    ALTER COLUMN status SET DEFAULT 'PENDING';
UPDATE abonnement.subscription
SET status = CASE LOWER(status)
    WHEN 'active' THEN 'ACTIVE'
    WHEN 'resiliee' THEN 'CANCELLED'
    WHEN 'expiree' THEN 'EXPIRED'
    ELSE 'FAILED'
END;
ALTER TABLE abonnement.subscription
    ADD CONSTRAINT subscription_status_check
    CHECK (status IN ('PENDING', 'ACTIVE', 'EXPIRED', 'CANCELLED', 'FAILED'));

ALTER TABLE abonnement.subscription
    ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN IF NOT EXISTS external_reference VARCHAR(64);

ALTER TABLE abonnement.simulated_payment
    DROP CONSTRAINT IF EXISTS simulated_payment_provider_check,
    DROP CONSTRAINT IF EXISTS simulated_payment_status_check;
UPDATE abonnement.simulated_payment
SET provider = CASE WHEN provider = 'MTN MoMo' THEN 'MTN_MOMO' ELSE 'ORANGE_MONEY' END,
    status = CASE LOWER(status)
        WHEN 'reussi' THEN 'SUCCESS'
        WHEN 'echoue' THEN 'FAILED'
        ELSE 'PENDING'
    END;
ALTER TABLE abonnement.simulated_payment
    ADD COLUMN IF NOT EXISTS currency VARCHAR(10) NOT NULL DEFAULT 'FCFA',
    ADD COLUMN IF NOT EXISTS reference VARCHAR(64),
    ADD COLUMN IF NOT EXISTS scenario VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    ADD COLUMN IF NOT EXISTS result_message TEXT,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();
ALTER TABLE abonnement.simulated_payment
    ADD CONSTRAINT simulated_payment_provider_check
    CHECK (provider IN ('MTN_MOMO', 'ORANGE_MONEY', 'MTN MoMo', 'Orange Money')),
    ADD CONSTRAINT simulated_payment_status_check
    CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'simule', 'reussi', 'echoue'));

CREATE UNIQUE INDEX IF NOT EXISTS ux_simulated_payment_reference
    ON abonnement.simulated_payment(reference)
    WHERE reference IS NOT NULL;
CREATE INDEX IF NOT EXISTS ix_subscription_user_status
    ON abonnement.subscription(user_id, status, ends_at);
