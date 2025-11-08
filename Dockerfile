FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Gradle wrapper and build files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Copy source code
COPY src src

# Make gradlew executable
RUN chmod +x ./gradlew

# Build the application
RUN ./gradlew build -x test

# Run the application
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "build/libs/jpa-homework-1.0-SNAPSHOT.jar"]

