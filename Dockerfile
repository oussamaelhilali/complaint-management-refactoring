FROM maven:3.10.2-eclipse-temurin-17-noble AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src
COPY tests ./tests

RUN mvn --batch-mode --no-transfer-progress clean verify

FROM eclipse-temurin:17-jre-noble

WORKDIR /app

RUN groupadd --gid 10001 complaint \
    && useradd --uid 10001 --gid complaint --no-create-home complaint \
    && mkdir -p /app/data /app/logs \
    && chown -R complaint:complaint /app

COPY --from=build /build/target/online-complaint-management-system.jar /app/application.jar

USER complaint

ENTRYPOINT ["java", "-jar", "/app/application.jar"]