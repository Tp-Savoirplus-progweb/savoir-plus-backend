# config-server

Serveur de configuration centralisée pour la plateforme Savoir Plus.

## Rôle

Centralise la configuration de tous les microservices. Les services métier n'ont plus à
maintenir leurs propres valeurs (URL de base, secrets, durées) — elles vivent dans un seul
lieu, versionné dans Git. Changer une valeur = un commit, pas sept rebuilds.

Backend actif : **native** (`classpath:/config`), par défaut en local. La migration vers un
backend **Git** (`spring.cloud.config.server.git.uri`) reste possible quand le dépôt de
configuration sera défini — voir la section **Configuration** ci-dessous.

## Port

| Service | Port |
|--------|------|
| config-server | 8888 |

## Spring Cloud

- Spring Boot 4.0.0
- Spring Cloud 2025.1.5 (BOM importé dans `<dependencyManagement>`)
- Java 21 (LTS)
- Actuator : `health` + `info` exposés, détails à `when_authorized`

## Lancement local

    ./mvnw spring-boot:run

Health check : `GET http://localhost:8888/actuator/health`

## Configuration

Les variables d'environnement sont lues au démarrage :

| Variable | Défaut | Rôle |
|----------|--------|------|
| `SERVER_PORT` | `8888` | Port d'écoute |
| `CONFIG_SEARCH_LOCATIONS` | `classpath:/config` | Dossier native (mode `native`) |
| `EUREKA_ENABLED` | `false` | Inscription dans Eureka |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | URL Eureka |

## Build & Docker

    ./mvnw clean package
    docker build -t config-server:local .

Image multi-stage, non-root (`spring`), base `eclipse-temurin:21-jre`.

## Tests

    ./mvnw test

1 test en contexte : `ConfigServerApplicationTests.contextLoads()` — chargé sans Eureka.

## Voir aussi

- `discovery-server` (8761) — annuaire Eureka
- `api-gateway` (8080) — point d'entrée unique
- `auth-service`, `catalog-service`, `learning-service`, `billing-service` (8081–8084) — services métier
