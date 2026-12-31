# API Gateway

Point d'entrée unique du front — route `/api/*` vers les services via Eureka.

- Port : `8080`
- Stack : Spring Boot 4.0.0 — Java 21 — Spring Cloud Gateway (Web MVC)
- Routes : `/api/auth/**` → auth-service, `/api/catalog/**` → catalog-service,
  `/api/learning/**` → learning-service, `/api/billing/**` → billing-service
- Dépendances : gateway-webmvc, eureka-client, actuator, jjwt
- Démarrage local : `./mvnw spring-boot:run` (nécessite discovery-server sur 8761)
- Image Docker : `docker build -t savoirplus-api-gateway ./` depuis ce dossier