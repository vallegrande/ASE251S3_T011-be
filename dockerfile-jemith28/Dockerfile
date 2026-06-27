# Etapa 1: compilación con Maven (official image, Java 21 compatible with Spring Boot 3.5.x)
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: ejecución con Java (official image)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

#docker build -t jemith28/springboot-backend:1.0 -f dockerfile-jemith28/Dockerfile .