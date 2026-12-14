# syntax=docker/dockerfile:1

# --- Etapa 1: compilar con Maven (el JDK completo solo existe en esta etapa) ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# --- Etapa 2: imagen final liviana solo con el JRE ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S forja && adduser -S forja -G forja
COPY --from=build /app/target/forja-api-*.jar app.jar
USER forja
EXPOSE 8080
# Ajustado para contenedores pequeños (ej. 512 MB en el plan gratuito de Render)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
