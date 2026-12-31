# discovery-server

Serveur de découverte (Eureka) pour la plateforme Savoir Plus.

## Rôle

Annonceur-annuaire : tous les microservices s'y enregistrent au démarrage et se découvrent
entre eux sans configuration manuelle des URL. Sans Eureka, l'API Gateway et les services
métier donneraient des URL en dur — avec Eureka, ils utilisent `lb://` (Load Balancer).

## Port

| Service | Port |
|--------|------|
| discovery-server | 8761 |

## Spring Cloud

- Spring Boot 4.0.0
- Spring Cloud 2025.1.5 (BOM importé dans `<dependencyManagement>`)
- Java 21 (LTS)
- Actuator : `health` + `info` exposés, détails à `when_authorized`

## Lancement local

    ./mvnw spring-boot:run

Health check : `GET http://localhost:8761/actuator/health`
Dashboard Eureka : `GET http://localhost:8761/`

## Configuration

| Variable | Défaut | Rôle |
|----------|--------|------|
| `SERVER_PORT` | `8761` | Port d'écoute |
| `EUREKA_HOSTNAME` | `localhost` | Hostname annoncé aux clients |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | URL du serveur Eureka (interne) |

## Build & Docker

    ./mvnw clean package
    docker build -t discovery-server:local .

Image multi-stage, non-root (`spring`), base `eclipse-temurin:21-jre`.

## Tests

    ./mvnw test

1 test en contexte : `DiscoveryServerApplicationTests.contextLoads()` — chargé sans Eureka client.

## Voir aussi

- `config-server` (8888) — configuration centralisée
- `api-gateway` (8080) — point d'entrée unique
- `auth-service` (8081) · `catalog-service` (8082) · `learning-service` (8083) · `billing-service` (8084)