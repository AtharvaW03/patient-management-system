# Use Maven with Eclipse Temurin JDK 21 as the build stage
FROM maven:3.9.9-eclipse-temurin-21 AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy the Maven project file to leverage Docker cache for dependencies
COPY pom.xml .

# Download all project dependencies offline to cache them in a separate layer
RUN mvn dependency:go-offline -B

# Copy the application source code into the container
COPY src ./src

# Build the application and create the JAR file
RUN mvn clean package

# Use Eclipse Temurin JDK 21 as the runtime stage for a smaller final image
FROM eclipse-temurin:21-jdk AS runner

# Set the working directory for the runtime container
WORKDIR /app

# Copy the built JAR file from the builder stage to the runtime stage
COPY --from=builder ./app/target/billing-service-0.0.1-SNAPSHOT.jar ./app.jar

# Expose port 4001 and 9001 for the application
EXPOSE 4001
EXPOSE 9001

# Define the command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]