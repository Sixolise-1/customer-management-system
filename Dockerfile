# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy only the POM first so dependency layers are cached
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline

# Copy sources and build the executable jar
COPY src ./src
RUN mvn -B -DskipTests clean package

# ---------- Stage 2: run ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as non-root
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy only the repackaged executable jar
COPY --from=build /app/target/customer-management-system-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]