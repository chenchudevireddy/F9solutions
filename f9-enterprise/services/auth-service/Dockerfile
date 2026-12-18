# ─── Stage 1: Build ───────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17-alpine AS build

WORKDIR /workspace

# Copy dependency descriptors first to maximise Docker layer caching.
# The dependency layer is only invalidated when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy full source tree and produce the executable fat JAR
COPY src ./src
RUN mvn package -DskipTests -B

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

# Install curl for the Docker health-check
RUN apk add --no-cache curl

# Create a non-root user and group
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy only the executable JAR from the build stage
COPY --from=build /workspace/target/auth-service-*.jar app.jar

# Transfer ownership so the non-root user can read the JAR
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8081

# Health-check: Spring Actuator /actuator/health endpoint
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
