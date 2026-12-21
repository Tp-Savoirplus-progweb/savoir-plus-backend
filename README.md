# savoir-plus-backend
API Spring Boot (microservices) de Savoir+, plateforme de streaming éducatif (TP Programmation Web 
# savoir-plus-backend

API Spring Boot (microservices) de **Savoir+**, plateforme de streaming éducatif — TP Programmation Web4GI.

## Objectif

Exposer le backend de l'application Savoir+ sous forme de microservices Spring Boot :
discovery, config, passerelle et services métiers.

## Les 7 microservices

| Service | Port | Rôle |
|---|---|---|
| `discovery-server` | 8761 | Eureka Server — registre de découverte |
| `config-server` | 8888 | Config Server Spring Cloud — configuration centralisée |
| `api-gateway` | 8080 | Spring Cloud Gateway MVC — passerelle unique (routes `/api/*`) |
| `auth-service` | 8081 | Authentification (JWT) |
| `catalog-service` | 8082 | Catalogue (pays, systèmes, années, matières) |
| `learning-service` | 8083 | Parcours d'apprentissage et leçons |
| `billing-service` | 8084 | Facturation et abonnements |

## Stack

- **Spring Boot** 4.0.0
- **Java** 21
- **Spring Cloud** 2025.1.5
- **Maven** 3.10.2 (via le wrapper `./mvnw`)
- **PostgreSQL** pour les services métiers (Flyway)

## Arborescence

```
.
├── auth-service/         ← Authentification
├── catalog-service/      ← Catalogue
├── learning-service/    ← Apprentissage
├── billing-service/      ← Facturation
├── api-gateway/          ← Passerelle
├── config-server/        ← Configuration
├── discovery-server/     ← Registre de découverte (Eureka)
├── Dockerfile            ← À venir
├── docker-compose.yml    ← À venir
└── CONTRIBUTING.md       ← Règles de travail de l'équipe
```

## Démarrage

Chaque service peut démarrer indépendamment :

```bash
cd <service-name>
./mvnw spring-boot:run
```

Le wrapper `./mvnw` télécharge automatiquement Maven 3.10.2 — pas besoin d'installer Maven manuellement.

L'ordre de démarrage recommandé : `discovery-server` → `config-server` → `api-gateway` → business services.

## Conventions et Git

Voir `CONTRIBUTING.md`.
- `main` : version finale — aucune écriture directe (PR obligatoire)
- `dev` : travail commun, fusion via PR
- branche par fonctionnalité : `type/nom-fonctionnalite` (ex. `feat/...`, `chore/...`)

## État

L'initialisation des scaffolds et du wrapper a été poussée sur `chore/environnement`.
La phase de développement est en cours.
