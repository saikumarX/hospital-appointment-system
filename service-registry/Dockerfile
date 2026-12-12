# ---------- Stage 1: build the JAR with Maven (no Java/Maven needed on your laptop) ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# The cache mount keeps downloaded jars between builds, so rebuilds are fast
RUN --mount=type=cache,target=/root/.m2 mvn -B -DskipTests package

# ---------- Stage 2: small image that only runs the JAR ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
