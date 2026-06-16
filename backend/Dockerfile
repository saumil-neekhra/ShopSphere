FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /build
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl

# Copy all build artifacts
COPY --from=builder /build/config-server/target/*.jar config-server.jar
COPY --from=builder /build/eureka-server/target/*.jar eureka-server.jar
COPY --from=builder /build/api-gateway/target/*.jar api-gateway.jar
COPY --from=builder /build/auth-service/target/*.jar auth-service.jar
COPY --from=builder /build/catalog-service/target/*.jar catalog-service.jar
COPY --from=builder /build/order-service/target/*.jar order-service.jar
COPY --from=builder /build/admin-service/target/*.jar admin-service.jar
COPY --from=builder /build/notification-service/target/*.jar notification-service.jar

COPY start-all.sh start-all.sh
RUN chmod +x start-all.sh

EXPOSE 8080 8761

ENTRYPOINT ["./start-all.sh"]
