# --- Build stage ---
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests


# --- Run stage ---
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN useradd --create-home --shell /bin/false appuser

COPY --from=build /app/target/*.jar app.jar

RUN mkdir -p /app/uploads /app/logs \
    && chown -R appuser:appuser /app

USER appuser

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]