#!/bin/bash

echo "Building PhonePe Payment System..."

# Build parent project
echo "Building parent project..."
mvn clean install -DskipTests

# Build common module first
echo "Building common module..."
cd common
mvn clean install -DskipTests
cd ..

# Build all services
services=("eureka-server" "config-server" "api-gateway" "user-service" "wallet-service" "payment-service" "transaction-service" "notification-service" "merchant-service")

for service in "${services[@]}"
do
    echo "Building $service..."
    cd $service
    mvn clean package -DskipTests
    cd ..
done

echo "Build completed successfully!"
echo "Run 'docker-compose up -d' to start all services"