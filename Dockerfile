# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy root pom.xml
COPY pom.xml .

# Copy necessary modules
COPY tascaeats-api ./tascaeats-api
COPY tascaeats-server ./tascaeats-server
COPY tascaeats-client ./tascaeats-client
COPY tascaeats-delivery ./tascaeats-delivery

# Build only the API and Server modules
# -pl: project list
# -am: also make dependencies
RUN mvn clean package -DskipTests -pl tascaeats-api,tascaeats-server -am

# Stage 2: Run the application
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy the server JAR from the builder stage
COPY --from=builder /app/tascaeats-server/target/tascaeats-server-1.0.jar app.jar

# Expose ports (8080 for REST, 9090 for gRPC)
EXPOSE 8080 9090

ENTRYPOINT ["java", "-jar", "app.jar"]
