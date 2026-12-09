FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/intranet-1.0.0.jar app.jar
RUN mkdir uploads && chown 10001 uploads
USER 10001
ENTRYPOINT ["java", "-jar", "app.jar"]
