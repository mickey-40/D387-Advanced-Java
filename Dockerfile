# Stage 1: Build Angular front end
FROM node:18-alpine AS frontend-build
WORKDIR /app
COPY src/main/UI/ ./
RUN npm install && npm run build

# Stage 2: Build Spring Boot back end
FROM maven:3.8.6-eclipse-temurin-17 AS backend-build

WORKDIR /app

COPY pom.xml .
COPY src ./src

# Build with installed Maven instead of wrapper
RUN mvn clean package -DskipTests

# Stage 3: Run app
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=backend-build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
