FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY demo-services/order-service/pom.xml pom.xml
COPY demo-services/order-service/src src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/target/*.jar /app/app.jar

EXPOSE 8083
HEALTHCHECK --interval=15s --timeout=3s --start-period=35s --retries=5 CMD curl -fsS http://127.0.0.1:8083/actuator/health || exit 1
ENTRYPOINT ["java","-jar","/app/app.jar"]
