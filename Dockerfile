FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests clean package

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

RUN apt-get update && \
    apt-get install -y --no-install-recommends curl && \
    groupadd --system spring && \
    useradd --system --gid spring spring && \
    rm -rf /var/lib/apt/lists/*

COPY --from=build /workspace/target/taskflow-api-0.0.1-SNAPSHOT.jar app.jar

USER spring:spring
EXPOSE 3000

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
