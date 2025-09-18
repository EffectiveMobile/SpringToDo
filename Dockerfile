FROM eclipse-temurin:17-jdk-jammy
ARG JAR_FILE=module1/target/module1-1.0-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
