# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the built jar
COPY --from=build /app/target/*.jar app.jar

# Copy the OpenTelemetry agent
COPY lib/opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar

EXPOSE 8080

ENTRYPOINT ["java", \
"-javaagent:/app/opentelemetry-javaagent.jar", \
"-Dotel.service.name=product-management-backend", \
"-Dotel.traces.exporter=otlp", \
"-Dotel.exporter.otlp.endpoint=http://otel-collector:4318", \
"-Dotel.exporter.otlp.protocol=http/protobuf", \
"-Dotel.metrics.exporter=none", \
"-Dotel.logs.exporter=none", \
"-jar", "/app/app.jar"]