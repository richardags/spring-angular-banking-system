FROM openjdk:17-slim

WORKDIR /app

COPY target/bank-app-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]