FROM maven:3.9-eclipse-temurin-17 AS builder

COPY . /build
WORKDIR /build

RUN mvn clean package -q -DskipTests

FROM eclipse-temurin:17-alpine

COPY --from=builder /build/target/tascaeats-delivery-service-1.0.jar /app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app.jar"]
