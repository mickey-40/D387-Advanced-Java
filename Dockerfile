# Stage 1: Build Angular front end
FROM node:18-alpine AS frontend-build
WORKDIR /app
COPY src/main/ui/ ./
RUN npm install && npm run build

# Stage 2: Build Spring Boot back end
FROM maven:3.9.4-eclipse-temurin-17 AS backend-build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Stage 3: Run app with built Angular in resources/static
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy Spring Boot JAR
COPY --from=backend-build /app/target/*.jar app.jar

# Copy Angular dist files to Spring Boot's static resources
COPY --from=frontend-build /app/dist/ /app/resources/static/

# Expose port 8080
EXPOSE 8080

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
