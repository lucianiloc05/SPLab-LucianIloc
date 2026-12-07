# Stage 1: Compile the TypeScript frontend
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Stage 2: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /app/backend
COPY pom.xml .
COPY src ./src
COPY --from=frontend-build /app/src/main/resources/static/app.js ./src/main/resources/static/app.js
RUN mvn clean package -DskipTests

# Stage 3: Run the combined application
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend-build /app/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
