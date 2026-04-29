# Use official Java image
FROM eclipse-temurin:21-jdk

# Set working directory
WORKDIR /app

# Copy jar file (dynamic name support)
COPY target/*.jar app.jar

# Expose port (Render uses 8080 by default)
EXPOSE 8080

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]