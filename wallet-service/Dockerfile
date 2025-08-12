FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/wallet-service-1.0.0.jar app.jar

EXPOSE 8082
EXPOSE 9092

ENTRYPOINT ["java", "-jar", "app.jar"]