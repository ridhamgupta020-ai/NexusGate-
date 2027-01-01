FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY control-plane/pom.xml pom.xml
COPY control-plane/src src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/target/*.jar /app/app.jar
COPY infrastructure/docker/load-env.sh /app/load-env.sh
RUN chmod 0555 /app/load-env.sh
EXPOSE 8090
HEALTHCHECK --interval=15s --timeout=3s --start-period=35s --retries=5 CMD curl -fsS http://127.0.0.1:8090/actuator/health || exit 1
ENTRYPOINT ["/app/load-env.sh"]
