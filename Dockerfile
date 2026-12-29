# ---------- Stage 1: Build the Spring Boot jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache Maven dependencies first (only re-downloads when pom.xml changes)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the application (tests skipped for faster image builds)
COPY src ./src
RUN mvn -B clean package -DskipTests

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
