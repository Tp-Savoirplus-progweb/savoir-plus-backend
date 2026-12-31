# API Gateway (la passerelle)

Porte d'entrée unique du site : elle reçoit les demandes sur le port `8080` et les transmet au bon
service. Java 21, Spring Boot 4.0.0, Spring Cloud Gateway (Web MVC).

## Routes

Les routes sont dans `src/main/resources/application.yaml`. La première qui convient est utilisée.

| Adresse demandée | Service | Adresse reçue par le service |
|---|---|---|
| `/api/auth/**` | auth-service | `/auth/...` |
| `/api/catalog/search`, `/api/catalog/lessons/search` | catalog-service | `/catalog/...` |
| `/api/catalog/**`, `/api/catalogue/**` | catalog-service | inchangée |
| `/api/learning/**` | learning-service (ne démarre pas encore) | inchangée |
| `/api/billing/**` | billing-service | inchangée |

La passerelle appelle chaque service directement par son adresse. Elle n'a pas besoin
de `discovery-server` (Eureka), qui ne démarre pas encore.

## Variables

| Variable | Valeur par défaut |
|---|---|
| `SERVER_PORT` | `8080` |
| `AUTH_SERVICE_URL` | `http://localhost:8081` |
| `CATALOG_SERVICE_URL` | `http://localhost:8082` |
| `LEARNING_SERVICE_URL` | `http://localhost:8083` |
| `BILLING_SERVICE_URL` | `http://localhost:8084` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` (plusieurs sites : séparés par des virgules) |
| `EUREKA_ENABLED` | `false` |

## CORS

Seule la passerelle répond au navigateur pour le CORS (`CorsConfig.java`). Elle retire l'en-tête
`Origin` avant de transmettre, pour que les services ne répondent pas une deuxième fois.

La passerelle ne vérifie pas les jetons de connexion : chaque service protège ses propres adresses.

## Lancer et tester

```bash
./mvnw spring-boot:run   # démarrer
./mvnw test              # tester
```

Avec Docker, depuis la racine du dépôt :
`docker compose up --build -d --no-deps api-gateway`
