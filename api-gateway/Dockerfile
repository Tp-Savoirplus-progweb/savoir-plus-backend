# compilation maven et java

FROM maven:3.10-eclipse-temurin-21 AS build
WORKDIR /app

# Les dépendances d'abord : cette couche reste en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# exécution (JRE seul, utilisateur non-root)
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]