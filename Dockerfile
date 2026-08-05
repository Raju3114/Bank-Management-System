# ============================================================
# NovaBank — multi-stage Docker build
#
# Stage 1: Build the React frontend (Vite -> dist/)
# Stage 2: Build the backend fat JAR (Maven)
# Stage 3: Runtime — JRE + app jar + built frontend, server-only mode
#
# Configure at runtime via environment variables:
#   PORT, DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD, FRONTEND_URL
# See docs/DEPLOYMENT.md.
# ============================================================

# ---- Stage 1: frontend build ----
FROM node:20-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---- Stage 2: backend build ----
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -q -B package

# ---- Stage 3: runtime ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=backend /app/target/bank-management-system-1.0.0-jar-with-dependencies.jar app.jar
# The Java HTTP server serves the built frontend from ./frontend/dist
COPY --from=frontend /app/frontend/dist ./frontend/dist

EXPOSE 8080
# Headless deployment: no interactive console, REST API only
ENV APP_MODE=server

CMD ["java", "-jar", "app.jar"]
