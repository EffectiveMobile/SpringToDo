FROM eclipse-temurin:17-jdk-alpine

LABEL authors="Даниил"

WORKDIR /app

COPY target/SpringToDo-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]