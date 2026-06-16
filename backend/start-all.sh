#!/bin/sh

# JVM memory tuning parameters to fit all services in a low-resource environment
JVM_OPTS="-Xms24m -Xmx64m -XX:MaxMetaspaceSize=64m -XX:ReservedCodeCacheSize=24m -Xss256k -Djava.security.egd=file:/dev/./urandom"

echo "============================================="
echo "Starting ShopSphere Microservices Ecosystem..."
echo "Memory Tuning: $JVM_OPTS"
echo "============================================="

# 1. Start Config Server
echo "Launching Config Server on port 8888..."
java $JVM_OPTS -jar /app/config-server.jar > /tmp/config-server.log 2>&1 &
CONFIG_PID=$!

# Wait for Config Server to start
echo "Waiting for Config Server to initialize..."
sleep 15

# 2. Start Eureka Server
echo "Launching Eureka Server on port 8761..."
java $JVM_OPTS -jar /app/eureka-server.jar > /tmp/eureka-server.log 2>&1 &
EUREKA_PID=$!

# Wait for Eureka Server to start
echo "Waiting for Eureka Server to initialize..."
sleep 15

# 3. Start API Gateway
echo "Launching API Gateway on port 8080..."
java $JVM_OPTS -jar /app/api-gateway.jar > /tmp/api-gateway.log 2>&1 &
GATEWAY_PID=$!

# 4. Start Domain Services
echo "Launching Auth Service..."
java $JVM_OPTS -jar /app/auth-service.jar > /tmp/auth-service.log 2>&1 &
AUTH_PID=$!

echo "Launching Catalog Service..."
java $JVM_OPTS -jar /app/catalog-service.jar > /tmp/catalog-service.log 2>&1 &
CATALOG_PID=$!

echo "Launching Order Service..."
java $JVM_OPTS -jar /app/order-service.jar > /tmp/order-service.log 2>&1 &
ORDER_PID=$!

echo "Launching Admin Service..."
java $JVM_OPTS -jar /app/admin-service.jar > /tmp/admin-service.log 2>&1 &
ADMIN_PID=$!

echo "Launching Notification Service..."
java $JVM_OPTS -jar /app/notification-service.jar > /tmp/notification-service.log 2>&1 &
NOTIFICATION_PID=$!

echo "All services initiated."
echo "Redirecting microservice logs to console with prefixes..."

# Tail logs of all services concurrently, prefixing each line
tail -f /tmp/config-server.log | sed 's/^/[CONFIG-SERVER] /' &
tail -f /tmp/eureka-server.log | sed 's/^/[EUREKA-SERVER] /' &
tail -f /tmp/api-gateway.log | sed 's/^/[API-GATEWAY] /' &
tail -f /tmp/auth-service.log | sed 's/^/[AUTH-SERVICE] /' &
tail -f /tmp/catalog-service.log | sed 's/^/[CATALOG-SERVICE] /' &
tail -f /tmp/order-service.log | sed 's/^/[ORDER-SERVICE] /' &
tail -f /tmp/admin-service.log | sed 's/^/[ADMIN-SERVICE] /' &
tail -f /tmp/notification-service.log | sed 's/^/[NOTIFICATION-SERVICE] /' &

# Monitor background processes and keep container active
while true; do
    # Check health of processes
    for pid in $CONFIG_PID $EUREKA_PID $GATEWAY_PID $AUTH_PID $CATALOG_PID $ORDER_PID $ADMIN_PID $NOTIFICATION_PID; do
        if ! kill -0 $pid 2>/dev/null; then
            echo "Warning: A microservice process (PID $pid) has terminated."
        fi
    done
    sleep 30
done
