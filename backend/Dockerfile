# ==============================
# Stage 1: Build
# ==============================
FROM gradle:8-jdk17 AS build

WORKDIR /app
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
# Download dependencies first (cache layer)
RUN gradle dependencies --no-daemon || true
COPY src ./src
RUN gradle build -x test --no-daemon

# ==============================
# Stage 2: Runtime
# ==============================
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S gatezy && adduser -S gatezy -G gatezy

WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar

RUN chown gatezy:gatezy app.jar
USER gatezy

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=40s \
    CMD wget --spider -q http://localhost:8080/api/v1/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
