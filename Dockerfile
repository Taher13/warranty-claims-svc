FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17.0.13_11-jre
WORKDIR /app
COPY --from=build /src/target/warranty-claims-svc-0.1.0.jar /app/app.jar
COPY var ./var
COPY config ./config
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
