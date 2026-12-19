# Build stage: JDK 21 on Debian/Ubuntu so protoc runs with glibc and Gradle caches dependencies.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle/wrapper/ gradle/wrapper/
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
# Pre-populate the Gradle dependency cache using --mount=type=cache before copying src/.
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon dependencies

COPY src/ src/
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon installDist -x test

# Runtime stage: JRE 21 only, non-root user, and /data directory owned by the app user.
FROM eclipse-temurin:21-jre AS runtime
ENV DB_PATH=/data/database.db
ENV GRPC_BIND_HOST=0.0.0.0

RUN useradd --system --uid 10001 --create-home appuser \
    && mkdir -p /app /data \
    && chown -R appuser:appuser /app /data

WORKDIR /app
COPY --from=build --chown=appuser:appuser /workspace/build/install/library/ ./

USER appuser
EXPOSE 7070 50051

ENTRYPOINT ["/app/bin/library"]
