# ---- 1. build the React app ----
FROM node:22-alpine AS ui
WORKDIR /ui
COPY frontend/package*.json ./
RUN npm install --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# ---- 2. build the single jar (React files are copied in, Node step is skipped) ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline -Dskip.installnodenpm -Dskip.npm || true
COPY src ./src
COPY --from=ui /ui/dist ./frontend/dist
RUN mvn -q -B -DskipTests -Dskip.installnodenpm -Dskip.npm package

# ---- 3. run ----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home appuser
COPY --from=build /app/target/app.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
