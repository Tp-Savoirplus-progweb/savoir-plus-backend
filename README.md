# Savoir+ : back-end

API de **Savoir+**, plateforme de streaming éducatif pour les élèves du Cameroun : comptes, catalogue
de leçons vidéo, recherche, abonnement avec paiement simulé et notifications.

Le back-end est découpé en plusieurs petits services (des « microservices »). Ce projet est réalisé
dans le cadre du **TP de Programmation Web (niveau 4)** par un groupe de 10 étudiants.

➡️ Site web (front-end) : [savoir-plus-frontend](https://github.com/Tp-Savoirplus-progweb/savoir-plus-frontend)

## Technologies

| Technologie | Pourquoi ce choix |
|---|---|
| Java 21 | Version récente et stable du langage. |
| Spring Boot 4.0.0 | Crée une API web avec peu de réglages. |
| Spring Cloud 2025.1.5 | Fournit la passerelle qui réunit les services. |
| Spring Security et jjwt 0.12.6 | Protègent les adresses avec un jeton de connexion (JWT). |
| Spring Data JPA | Lit et écrit dans la base avec des classes Java. |
| Flyway | Crée les tables automatiquement au démarrage, de la même façon chez tout le monde. |
| PostgreSQL 16 | Base de données fiable et gratuite. |
| Maven (`./mvnw`) | Télécharge les dépendances, teste et construit. |
| Docker Compose | Lance la base et les services avec les mêmes réglages partout. |

## Les services

| Service | Port | Rôle | État |
|---|---:|---|---|
| `api-gateway` | 8080 | Passerelle : porte d'entrée unique du site | Fonctionne |
| `auth-service` | 8081 | Inscription, connexion, profil, gestion des élèves | Fonctionne |
| `catalog-service` | 8082 | Pays, classes, matières, leçons, vidéos, recherche | Fonctionne |
| `billing-service` | 8084 | Abonnements, paiement simulé, notifications | Fonctionne |
| `learning-service` | 8083 | Suivi, j'aime, commentaires | Fonctionne |
| `discovery-server` | 8761 | Annuaire des services (Eureka) | Ne démarre pas encore (classe principale vide) |
| `config-server` | 8888 | Réglages centralisés | Ne démarre pas encore (classe principale vide) |

Les cinq services qui fonctionnent n'ont pas besoin des deux autres.

## Le chemin d'une demande

```
Site (port 3000)  →  Passerelle (8080)  →  Service (8081 à 8084)  →  Base PostgreSQL (5432)
```

La passerelle choisit le service d'après l'adresse :

| Adresse demandée | Service | Adresse reçue par le service |
|---|---|---|
| `/api/auth/...` | auth-service | `/auth/...` |
| `/api/catalog/search`, `/api/catalog/lessons/search` (recherche) | catalog-service | `/catalog/...` |
| `/api/catalogue/...`, `/api/catalog/...` (le reste) | catalog-service | inchangée |
| `/api/billing/...` | billing-service | inchangée |
| `/api/learning/...` | learning-service | inchangée |

Une seule base, `savoirplus`, avec un espace (« schéma ») par service : `auth`, `catalogue`,
`abonnement`, `interactions`.

Certains services s'appellent entre eux : à la publication d'une leçon, `catalog-service` prévient
`billing-service`, qui demande à `auth-service` les élèves de la classe pour les notifier.

## Prérequis

- Java 21
- PostgreSQL 16, ou Docker avec Docker Compose
- Pas besoin d'installer Maven : `./mvnw` s'en charge (connexion Internet la première fois)

## Variables

Toutes ont une valeur par défaut pour le développement.

| Variable | Utilisée par | Rôle |
|---|---|---|
| `JWT_SECRET` | auth, catalog, billing, learning | Secret qui signe les jetons (au moins 32 caractères). **Le même pour les quatre.** |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | auth, catalog, billing, learning | Connexion à la base |
| `AUTH_SERVICE_URL` | passerelle, billing | Adresse d'auth-service (défaut `http://localhost:8081`) |
| `CATALOG_SERVICE_URL` | passerelle | Adresse de catalog-service (défaut `http://localhost:8082`) |
| `BILLING_SERVICE_URL` | passerelle, catalog | Adresse de billing-service (défaut `http://localhost:8084`) |
| `LEARNING_SERVICE_URL` | passerelle | Adresse de learning-service (défaut `http://localhost:8083`) |
| `STORAGE_ROOT_DIR` | catalog | Dossier des vidéos et images (défaut `./uploads`) |
| `CORS_ALLOWED_ORIGINS` | passerelle, catalog | Sites autorisés (défaut `http://localhost:3000`) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | auth | Compte admin créé au démarrage s'il n'y en a aucun |
| `JWT_EXPIRATION_MINUTES` | auth | Durée d'un jeton (défaut 60) |
| `EUREKA_ENABLED` | les services et la passerelle | `false` par défaut |

⚠️ La valeur par défaut de `JWT_SECRET` d'`auth-service` et de `learning-service` est **différente** de
celle de `catalog-service` et `billing-service`.
En local, il faut donc toujours définir cette variable, sinon `catalog-service` et `billing-service`
refusent les jetons de connexion.

Les valeurs par défaut ne conviennent pas à un site mis en ligne : changer au minimum `JWT_SECRET`,
`ADMIN_PASSWORD` et le mot de passe de la base.

## Démarrage local

**1. La base `savoirplus`.** Le plus simple, avec Docker (le port 5432 doit être libre) :

```bash
docker compose up -d postgres
```

Sinon, créer une base `savoirplus` dans ton PostgreSQL et, au besoin, définir `DB_USER` et
`DB_PASSWORD`.

**2. Les services**, chacun dans son terminal, en partant du dossier du dépôt. Dans **chaque**
terminal, définir d'abord le même secret :

```bash
export JWT_SECRET="remplace-moi-par-la-meme-longue-phrase-dans-chaque-terminal"
```

```bash
cd auth-service && ./mvnw spring-boot:run
```

```bash
cd catalog-service && ./mvnw spring-boot:run
```

```bash
cd billing-service && ./mvnw spring-boot:run
```

```bash
cd learning-service && ./mvnw spring-boot:run
```

```bash
cd api-gateway && ./mvnw spring-boot:run
```

L'API répond alors sur http://localhost:8080.

## Démarrage avec Docker

Le port **5432 doit être libre** : arrêter d'abord tout autre PostgreSQL qui l'utilise.

```bash
docker compose up --build -d auth-service catalog-service billing-service learning-service
docker compose up --build -d --no-deps api-gateway
```

La première commande lance aussi la base. L'option `--no-deps` évite de lancer `discovery-server`,
qui ne démarre pas encore. Ne pas utiliser `docker compose up` seul, pour la même raison.

Pour arrêter : `docker compose stop`. Les réglages (dont le secret des jetons) sont écrits dans
`docker-compose.yml` : ils servent au développement uniquement.

## Données de démonstration

Réservées au développement. À charger sur une **base neuve**, **après le premier démarrage** des
services (ce sont eux qui créent les tables).

Avec la base de Docker Compose, depuis le dossier du dépôt :

```bash
for fichier in 01_catalogue 02_auth 03_interactions 04_abonnement; do
  docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U postgres -d savoirplus < db/seed/$fichier.sql
done
```

Avec un PostgreSQL installé sur l'ordinateur, utiliser `psql -h localhost -U postgres -d savoirplus -f`
suivi du nom de chaque fichier, dans le même ordre.

- `01_catalogue.sql` : pays, classes, matières, chapitres et leçons. Les vidéos elles-mêmes ne sont
  pas fournies.
- `02_auth.sql` : les comptes de test.
- `04_abonnement.sql` : les formules d'abonnement.
- `03_interactions.sql` : progression, j'aime et commentaires de démonstration. Ses tables sont créées
  au démarrage de `learning-service`.

## Principales adresses de l'API

Toutes passent par la passerelle (`http://localhost:8080`). Une adresse protégée attend l'en-tête
`Authorization: Bearer <jeton>`, obtenu à la connexion. **admin** : réservé à l'administrateur.

### Comptes (auth-service)

| Adresse | Rôle | Accès |
|---|---|---|
| `POST /api/auth/register`, `/login` | Inscription, connexion | libre |
| `POST /api/auth/refresh`, `/logout` | Renouveler ou annuler son jeton | jeton |
| `GET /api/auth/me`, `PATCH /api/auth/profile` | Voir et modifier son profil | connecté |
| `POST /api/auth/profile/password` | Changer son mot de passe | connecté |
| `GET /api/auth/admin/users` | Liste des élèves | admin |
| `PATCH /api/auth/admin/users/{id}/status` | Désactiver ou réactiver un élève | admin |
| `GET /api/auth/admin/statistics` | Chiffres sur les élèves | admin |

### Catalogue (catalog-service)

Seule la recherche répond aujourd'hui en `/api/catalog/...`. La passerelle transmet aussi les autres
adresses `/api/catalog/...` sans les changer, mais sur `dev` aucune n'existe encore dans
catalog-service : utiliser `/api/catalogue/...`.

| Adresse | Rôle | Accès |
|---|---|---|
| `GET /api/catalogue/pays`, `/systemes`, `/cycles`, `/classes`, `/matieres`, `/chapitres` | Organisation des cours | libre |
| `POST`, `PUT`, `DELETE` sur ces mêmes adresses | Gérer l'organisation | libre ⚠️ |
| `GET /api/catalogue/lecons`, `/lecons/{id}` | Lire les leçons | libre |
| `POST`, `PUT`, `DELETE /api/catalogue/lecons`, `PATCH .../{id}/statut` | Gérer les leçons | libre ⚠️ |
| `POST /api/catalogue/lecons/{id}/vues` | Compter une vue | libre |
| `POST /api/catalogue/fichiers/upload` | Envoyer une vidéo ou une image | libre ⚠️ |
| `GET /api/catalogue/fichiers/{dossier}/{nom}` | Lire un fichier | libre |
| `GET /api/catalog/search`, `/api/catalog/lessons/search` | Rechercher une leçon | libre |
| `GET /api/catalogue/admin/statistiques` | Chiffres sur les leçons | admin |

⚠️ **Pas encore protégé :** ces actions sont aujourd'hui ouvertes à tous. Elles devront être
réservées à l'administrateur.

### Abonnements et notifications (billing-service)

| Adresse | Rôle | Accès |
|---|---|---|
| `GET /api/billing/plans`, `/plans/{id}` | Les formules | libre |
| `POST /api/billing/plans`, `PUT /plans/{id}`, `PATCH /plans/{id}/status` | Gérer les formules | admin |
| `POST /api/billing/subscriptions` | Choisir une formule | connecté |
| `GET /api/billing/subscriptions/me`, `/me/current`, `/{id}` | Voir ses abonnements | connecté |
| `POST /api/billing/subscriptions/{id}/cancel` | Résilier | connecté |
| `POST /api/billing/payments/simulate` | Payer (simulation) | connecté |
| `GET /api/billing/payments/me`, `/payments/{reference}` | Voir ses paiements | connecté |
| `GET /api/billing/notifications`, `/notifications/unread-count` | Ses notifications | connecté |
| `PATCH /api/billing/notifications/{id}/read`, `/notifications/read-all` | Marquer comme lu | connecté |
| `POST /api/billing/admin/notifications/new-lesson` | Notifier une nouvelle leçon | admin |
| `GET /api/billing/admin/subscriptions`, `/payments`, `/statistics` | Suivi des abonnements | admin |

## Paiements simulés

**Aucun argent réel n'est transféré.** `POST /api/billing/payments/simulate` reçoit :

```json
{ "subscriptionId": 1, "provider": "MTN_MOMO", "phone": "670000000", "scenario": "SUCCESS" }
```

- `provider` : `MTN_MOMO` ou `ORANGE_MONEY` ;
- `scenario` : `SUCCESS` (par défaut), `FAILED` ou `PENDING`, pour choisir le résultat ;
- le numéro de téléphone est enregistré masqué.

## Tests

Dans le dossier d'un des cinq services qui fonctionnent :

```bash
./mvnw test
```

Les tests n'ont pas besoin de base de données.

## Comptes de test

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Admin | `admin@savoirplus.test` | mot de passe communiqué à l'enseignant |
| Élève | `eleve@savoirplus.test` | mot de passe communiqué à l'enseignant |
| Élève (anglais) | `junior@savoirplus.test` | mot de passe communiqué à l'enseignant |

Le compte admin est créé au démarrage d'`auth-service`. Les comptes élèves viennent de
`db/seed/02_auth.sql`.

## Contribuer

Les règles de l'équipe (branches, commits, Pull Requests) sont dans [CONTRIBUTING.md](CONTRIBUTING.md).

## Équipe

| Rôle | Membre | Responsabilités |
|---|---|---|
| M1 | Léa | Chef de projet, README, relecture, notifications, tableau de bord admin, gestion des utilisateurs |
| M2 | Steve | Squelette du back-end, passerelle, sécurité JWT, communication entre services |
| M3 | Julio | Base de données, migrations, données de démonstration, recherche |
| M4 | Coretta | Connexion, inscription, profil, envoi et lecture des vidéos |
| M5 | Israel | Taxonomie, leçons, compteur de vues |
| M6 | Gabriella | J'aime, commentaires, à regarder plus tard, reprise de lecture |
| M7 | Bryan | Abonnement et paiement Mobile Money simulé |
| M8 | Philippe | Socle du front-end, français/anglais, accueil, catalogue |
| M9 | Kossi | Page de lecture, suivi, historique et progression |
| M10 | Ivano | Modération des commentaires, économie de données |

## Utilisation de l'IA

Une partie du code a pu être produite avec l'aide d'outils d'IA. Chaque usage est expliqué
et déclaré dans le rapport, comme le demande l'énoncé.
