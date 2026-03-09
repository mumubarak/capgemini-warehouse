# Simple dev Dockerfile: build and run in one stage
FROM maven:3.9.4-eclipse-temurin-21

WORKDIR /app

# Copy project
COPY pom.xml .
COPY src ./src

# Build application
RUN mvn -q -DskipTests package

# Environment variables
ENV SERVER_PORT=8080 \
    DB_URL=jdbc:postgresql://db:5432/warehouse \
    DB_USER=postgres \
    DB_PASS=postgres \
    JPA_DDL_AUTO=update

# Expose app port
EXPOSE 8080

# Run Spring Boot app
CMD ["java", "-jar", "target/capgemini-1.0-SNAPSHOT.jar"]