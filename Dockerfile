FROM maven:3.9-eclipse-temurin-17 AS builder
COPY pom.xml .
COPY tascaeats-api tascaeats-api
COPY tascaeats-server tascaeats-server
COPY tascaeats-client tascaeats-client
RUN mvn clean package -DskipTests

FROM docker.io/eclipse-temurin:17
VOLUME /tmp
RUN mkdir -p /app/
RUN mkdir -p /app/logs/
COPY --from=builder /tascaeats-server/target/tascaeats-server-1.0.jar /app/app.jar
EXPOSE 8080 9090
ENTRYPOINT ["java","-jar", "/app/app.jar"]
