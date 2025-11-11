# Multi-stage Dockerfile
# Builder: build the spring-boot fat jar
FROM maven:3.10.1-eclipse-temurin-21 as builder
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package --file pom.xml

# Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /workspace/target/*.jar app.jar

# Use PORT env var for 12-factor port binding; default 8080
ENV PORT=8080
EXPOSE ${PORT}

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT} -jar /app/app.jar"]
