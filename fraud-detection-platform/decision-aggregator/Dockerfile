FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY rules-engine/pom.xml rules-engine/
COPY decision-aggregator/pom.xml decision-aggregator/
RUN mvn -pl decision-aggregator -am dependency:go-offline -B -q
COPY decision-aggregator/src decision-aggregator/src
RUN mvn -pl decision-aggregator package -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/decision-aggregator/target/decision-aggregator-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
