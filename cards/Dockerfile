FROM eclipse-temurin:25-jdk
LABEL  maintainer="Mohamed - [EMAIL_ADDRESS]"

COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]