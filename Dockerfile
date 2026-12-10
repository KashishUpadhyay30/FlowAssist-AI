FROM node:22-alpine AS frontend-build
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /backend
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend-build /frontend/dist ./src/main/resources/static
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend-build /backend/target/flowassist-1.0.0.jar app.jar

ENV SERVER_ADDRESS=0.0.0.0
ENV FLOWASSIST_AI_ENABLED=false
ENV SPRING_DATASOURCE_URL="jdbc:h2:mem:flowassist;DB_CLOSE_DELAY=-1"
ENV SERVER_ERROR_INCLUDE_MESSAGE=never

EXPOSE 10000

ENTRYPOINT ["sh", "-c", "exec java -Xmx256m -jar app.jar --server.port=${PORT:-10000}"]