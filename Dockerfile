
# Stage 1: Build React frontend
FROM node:22-bookworm-slim AS frontend-build

WORKDIR /app/frontend

COPY frontend/ ./

RUN npm ci && npm run build


# Stage 2: Build Spring Boot backend
FROM maven:3.9.9-eclipse-temurin-21 AS backend-build

WORKDIR /workspace

COPY backend/ ./backend/

COPY --from=frontend-build /app/frontend/dist ./frontend/dist

WORKDIR /workspace/backend

RUN chmod +x mvnw && ./mvnw -Dexec.skip=true clean package


# Stage 3: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=backend-build /workspace/backend/target/shopsphere-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
