# ============================================================
# Stage 1 — Build (JDK 21 + Maven)
# ============================================================
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# 1. Copy only the Maven wrapper + pom.xml first → dependencies are cached
#    as a separate layer. Source changes won't re-download them.
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Make the wrapper executable and download dependencies (offline cache layer)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# 2. Now copy the source code and build the fat JAR (skip tests — they run in CI)
COPY src src
RUN ./mvnw package -DskipTests -B && \
    # Extract the layered JAR for a more cache-efficient runtime image
    java -Djarmode=layertools -jar target/*.jar extract --destination /app/layers

# ============================================================
# Stage 2 — Runtime (JRE 21 only, minimal image)
# ============================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

# OCI standard labels
LABEL org.opencontainers.image.title="shrnk-backend" \
      org.opencontainers.image.description="Shrnk URL shortener — Spring Boot backend" \
      org.opencontainers.image.source="https://github.com/shrnk/backend"

# Non-root user for security
RUN addgroup -S shrnk && adduser -S shrnk -G shrnk

WORKDIR /app

# Copy Spring Boot layers (most-stable → least-stable for optimal caching)
COPY --from=build /app/layers/dependencies/ ./
COPY --from=build /app/layers/spring-boot-loader/ ./
COPY --from=build /app/layers/snapshot-dependencies/ ./
COPY --from=build /app/layers/application/ ./

# Switch to non-root user
USER shrnk

# Expose the default Spring Boot port
EXPOSE 8080

# Health check — uses the actuator liveness probe
HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health/liveness || exit 1

# Exec form entrypoint — PID 1, receives signals properly
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "org.springframework.boot.loader.launch.JarLauncher"]
