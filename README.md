# savoir-plus-backend
API Spring Boot (microservices) de Savoir+, plateforme de streaming éducatif.

## Architecture

- Java 21
- Spring Boot 4.0.0
- Spring Cloud 2025.1.5
- Maven
- PostgreSQL et Flyway
- Eureka, Config Server et API Gateway

## Services

| Service | Port |
|---|---:|
| discovery-server | 8761 |
| config-server | 8888 |
| api-gateway | 8080 |
| auth-service | 8081 |
| catalog-service | 8082 |
| learning-service | 8083 |
| billing-service | 8084 |

## Prérequis

- Java 21
- Maven 3.9+
- PostgreSQL 16 ou Docker

## Variables principales

- `DB_URL` : URL JDBC PostgreSQL
- `DB_USER` : utilisateur PostgreSQL
- `DB_PASSWORD` : mot de passe PostgreSQL
- `JWT_SECRET` : secret HS256 partagé entre Auth et Billing
- `EUREKA_ENABLED` : active Eureka (`true` ou `false`)
- `EUREKA_URL` : adresse Eureka
- `CORS_ALLOWED_ORIGINS` : origines frontend autorisées

## Démarrage Docker

```bash
docker compose up --build
```

## Démarrage local

Démarrer PostgreSQL avec une base `savoirplus`, puis :

```bash
cd billing-service
mvn spring-boot:run
```

Le Billing Service peut démarrer sans Eureka avec `EUREKA_ENABLED=false`.

## API Abonnement

- `GET /api/billing/plans`
- `POST /api/billing/subscriptions`
- `GET /api/billing/subscriptions/me/current`
- `POST /api/billing/subscriptions/{id}/cancel`
- `POST /api/billing/payments/simulate`
- `GET /api/billing/payments/me`
- `GET /api/billing/admin/statistics`

Les paiements sont exclusivement simulés. Aucun transfert réel n’est effectué.

## Sécurité JWT

Les endpoints protégés attendent `Authorization: Bearer <jwt>`.
Le JWT doit contenir `sub` ou `userId` et `role` (`eleve` ou `admin`).

## Tests

```bash
cd billing-service
mvn test
```
