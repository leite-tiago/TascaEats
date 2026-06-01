# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY tascaeats-api ./tascaeats-api
COPY tascaeats-server ./tascaeats-server
COPY tascaeats-client ./tascaeats-client
COPY tascaeats-delivery ./tascaeats-delivery

RUN mvn clean package -DskipTests -pl tascaeats-api,tascaeats-delivery -am

# Stage 2: Run the application
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /app/tascaeats-delivery/target/tascaeats-delivery-1.0.jar app.jar
EXPOSE 8081 9091
ENTRYPOINT ["java", "-jar", "app.jar"]
