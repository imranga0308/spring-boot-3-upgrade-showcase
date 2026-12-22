FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app
ARG JAR_FILE=build/libs/hr-leave-service-1.0.0-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]