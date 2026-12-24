# Données de démonstration (`db/seed`)

Ces scripts SQL sont réservés au **développement uniquement** (ne jamais exécuter en production).

## Ordre d'exécution

Après l'application des migrations Flyway (`V1__init.sql`) des 4 services, exécuter dans cet ordre :

1. `01_catalogue.sql` — 1 pays, 2 systèmes, 2 cycles, 2 classes (`3e`, `4e`), 3 matières, 9 chapitres, 11 leçons (10 publiées + 1 brouillon)
2. `02_auth.sql` — 3 comptes de test (voir ci-dessous)
3. `03_interactions.sql` — 2 progressions, 5 visionnages, 2 j'aime, 3 « à regarder plus tard », 2 commentaires
4. `04_abonnement.sql` — 2 formules (`mensuel` 1000 FCFA / 30 j, `annuel` 10000 FCFA / 365 j)

```bash
psql "$DB_URL" -f db/seed/01_catalogue.sql
psql "$DB_URL" -f db/seed/02_auth.sql
psql "$DB_URL" -f db/seed/03_interactions.sql
psql "$DB_URL" -f db/seed/04_abonnement.sql
```

## Comptes de test

| Rôle | Email | Mot de passe | Classe | Langue |
|---|---|---|---|---|
| `admin` | `admin@savoirplus.test` | `Admin2026!` | — | `fr` |
| `eleve` | `eleve@savoirplus.test` | `Eleve2026!` | `4e` (id `2`) | `fr` |
| `eleve` | `junior@savoirplus.test` | `Eleve2026!` | `4e` (id `2`) | `en` |
