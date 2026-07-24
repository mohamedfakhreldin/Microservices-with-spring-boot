FROM eclipse-temurin:25-jdk

LABEL  maintainer="Mohamed - [EMAIL_ADDRESS]"

RUN apt-get update && apt-get install -y curl

COPY target/*.jar app.jar
#COPY target/libs/opentelemetry-javaagent.jar app/libs/opentelemetry-javaagent.jar


EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]