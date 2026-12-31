# Rapport individuel — M3 (Base de données et recherche)

**Rôle** : M3 — Base de données et recherche  
**Membre** : Julio  
**Projet** : Savoir+ (TP Programmation Web)

---

## 1. Architecture de la base de données

L'architecture retenue repose sur **une seule instance PostgreSQL** découpée en **4 schémas isolés**, un par microservice métier. Chaque microservice gère ses propres migrations Flyway (`V1__init.sql`) et applique `hibernate.ddl-auto=validate` afin de garantir que le schéma réel correspond toujours aux entités Java.

| Microservice | Port | Schéma PostgreSQL | Tables principales |
|---|---|---|---|
| `auth-service` | `8081` | `auth` | `app_user`, `revoked_token` |
| `catalog-service` | `8082` | `catalogue` | `country`, `educational_system`, `cycle`, `class`, `subject`, `class_subject`, `chapter`, `lesson` |
| `learning-service` | `8083` | `interactions` | `lesson_progress`, `lesson_view`, `lesson_like`, `watch_later`, `comment`, `moderation_action` |
| `billing-service` | `8084` | `abonnement` | `subscription_plan`, `subscription`, `simulated_payment`, `notification` |

### Règle d'indépendance entre services
**Aucune clé étrangère ne traverse un schéma appartenant à un autre service.** Les références inter-services (`user_id`, `lesson_id`, `chapter_id`, `class_id`) sont des colonnes entières vérifiées par l'API. Les clés étrangères (`ON DELETE CASCADE`) sont strictement limitées à l'intérieur de chaque schéma.

```mermaid
erDiagram
    country ||--o{ educational_system : "contient"
    educational_system ||--o{ cycle : "contient"
    cycle ||--o{ class : "contient"
    class ||--o{ class_subject : "enseigne"
    subject ||--o{ class_subject : "appartient"
    class_subject ||--o{ chapter : "organise"
    chapter ||--o{ lesson : "regroupe"

    app_user ||--o{ revoked_token : "revoque"
    comment ||--o{ moderation_action : "trace"
    subscription_plan ||--o{ subscription : "definit"
    subscription ||--o{ simulated_payment : "regle"
```

---

## 2. Contraintes d'intégrité et sécurité

- **E-mail unique insensible à la casse** : index unique sur `LOWER(email)` dans `auth.app_user`.
- **Unicité de l'abonnement actif** : index unique partiel sur `abonnement.subscription (user_id) WHERE status IN ('active', 'resiliee')`.
- **Cohérence d'une leçon publiée** : une leçon au statut `publiee` doit obligatoirement avoir une `published_at` et un `video_path`.
- **Rôle élève** : un compte avec `role = 'eleve'` doit obligatoirement être rattaché à une classe (`class_id IS NOT NULL`).
- **Suppression douce des commentaires** : `status IN ('publie', 'masque', 'supprime')`, jamais de suppression physique, avec journalisation dans `moderation_action`.
- **Mots de passe & paiements** : mots de passe hachés en BCrypt uniquement ; numéros Mobile Money masqués (`phone_masked`).

---

## 3. Données de démonstration (`db/seed/`)

Scripts réservés à l'environnement de développement (ordre d'exécution obligatoire) :
1. `01_catalogue.sql` : 1 pays (`CM`), 2 systèmes (Francophone, Anglophone), 2 cycles, 2 classes (`3e`, `4e`), 3 matières, 9 chapitres, 11 leçons (10 publiées, 1 brouillon).
2. `02_auth.sql` : 3 comptes de test (1 administrateur et 2 élèves).
3. `03_interactions.sql` : 2 progressions, 5 visionnages, 2 j'aime, 3 « à regarder plus tard », 2 commentaires.
4. `04_abonnement.sql` : 2 formules (`mensuel` 1000 FCFA / 30 jours, `annuel` 10000 FCFA / 365 jours).

Les séquences PostgreSQL (`setval`) sont resynchronisées à la fin de chaque script.

---

## 4. Recherche plein texte et filtres

### Côté Back-end (`catalog-service`)
- Endpoint exposé via la passerelle : `GET /api/catalog/lessons/search` (alias `/api/catalog/search`).
- Paramètres : `q` (mots-clés), `subjectId`, `chapterId`, `classId`, `page` (défaut `0`), `size` (défaut `12`, max `50`).
- **Stratégie de performance** :
  - Colonne stockée générée `search_vector` (`tsvector`) en français : titre pondéré **A**, description pondérée **B**.
  - Index **GIN** sur `search_vector` et index **GIN `pg_trgm`** sur `title` pour les correspondances partielles.
  - Utilisation de `websearch_to_tsquery('french', :query)` pour gérer les requêtes naturelles et `ts_rank_cd` pour le tri par pertinence.
  - Seules les leçons au statut `publiee` sont retournées (un brouillon n'est jamais exposé).
- Tests unitaires : `LessonSearchServiceTest` (normalisation de la requête, pagination, court-circuit si 0 résultat, bornage des paramètres).

### Côté Front-end (`savoir-plus-frontend`)
- Page `src/app/(eleve)/recherche/page.tsx` et composant `RechercheLecons.tsx`.
- Interface bilingue **FR/EN** (`src/langues/fr.ts`, `src/langues/en.ts`) et responsive (téléphone / ordinateur).
- Champ de recherche avec temporisation (*debounce* de 250 ms), filtres par **matière** et **chapitre** (dynamique selon la matière choisie), bouton de réinitialisation.
- Bascule automatique sur les données locales de démonstration si la passerelle API est hors ligne.

---

## 5. Tests d'API (Postman)

Une collection Postman complète et son environnement local sont fournis dans `postman/` (branche `feature/tests-postman`). Elle couvre :
- Santé de la passerelle (`GET /actuator/health`)
- `auth-service` (`login`, `register`, `me`, `refresh`) avec sauvegarde automatique du jeton JWT
- `catalog-service` (`countries`, `systems`, `years`, `subjects`, `lessons/search` avec et sans filtres)
- `learning-service` (`parcours`, `lecons`)
- `billing-service` (`subscriptions`, `invoices`)

---

## 6. Note sur la vérification locale

- `Java 21.0.11` et `PostgreSQL 17.4` sont présents sur le poste.
- L'exécution du wrapper `catalog-service/mvnw.cmd` échoue dans cet environnement lors du téléchargement de Maven 3.10.2 (erreur PowerShell sur le chemin contenant un espace). Les migrations, le code Java et la collection Postman ont été structurés pour s'exécuter avec une installation Maven locale ou Docker Compose.
- Vérifier la disponibilité de l'extension `pg_trgm` sur la base PostgreSQL hébergée avant la soutenance.
