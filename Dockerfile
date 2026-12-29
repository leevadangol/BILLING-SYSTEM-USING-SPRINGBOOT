# ---------- Stage 1: Build the Spring Boot jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Use Google's Maven Central mirror to avoid Maven Central HTTP 429 rate limits
COPY .mvn/settings.xml /root/.m2/settings.xml

# Copy project and build (with retry/backoff in case any download fails transiently)
COPY pom.xml .
COPY src ./src
RUN for i in 1 2 3; do \
      mvn -B -U clean package -DskipTests && break; \
      echo "Maven build attempt $i failed; retrying in 15s..."; \
      sleep 15; \
    done && test -f target/billing-system-1.0.0.jar

# ---------- Stage 2: Run with a lightweight JRE ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Run as a non-root user
RUN groupadd --system spring && useradd --system --gid spring spring

COPY --from=build /app/target/billing-system-1.0.0.jar app.jar
RUN chown -R spring:spring /app
USER spring

EXPOSE 8080

# Optional JVM tuning via JAVA_TOOL_OPTIONS, e.g. -e JAVA_TOOL_OPTIONS="-Xmx512m"
ENTRYPOINT ["java", "-jar", "app.jar"]
