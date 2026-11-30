
# Use Java 21 JDK image
FROM eclipse-temurin:21-jdk

# Set working directory
WORKDIR /app

# Copy Spring Boot JAR file
COPY target/*.jar app.jar

# Expose Spring Boot default port
EXPOSE 8080

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
