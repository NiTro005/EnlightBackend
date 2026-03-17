# syntax=docker/dockerfile:1

FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace

COPY gradle gradle
COPY gradlew gradlew
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY src src

RUN chmod +x ./gradlew && ./gradlew --no-daemon installDist -x test

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/build/install/EnlightAppBackend /app

ENV HOST=0.0.0.0
ENV PORT=8080

EXPOSE 8080

CMD ["./bin/EnlightAppBackend"]