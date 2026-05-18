FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml pom.xml
COPY desktop/pom.xml desktop/pom.xml
COPY desktop/src desktop/src
RUN mvn -f desktop/pom.xml package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/desktop/target/constellation-desktop-1.0.0.jar app.jar
ENV API_BASE_URL=http://host.docker.internal:8080
ENTRYPOINT ["java", "-jar", "app.jar"]
