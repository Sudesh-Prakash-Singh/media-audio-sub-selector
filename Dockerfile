# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Copy pom first for dependency caching
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre-jammy

# Install mkvtoolnix (required at runtime)
RUN apt-get update \
 && apt-get install -y mkvtoolnix \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Create non-root user matching host UID (avoids permission issues)
ARG UID=1000
RUN useradd -u ${UID} -m appuser
USER appuser

# Default config inside image (can be overridden by mount)
COPY src/main/resources/application.properties /config/application.properties

# Copy application jar
COPY --from=build /build/target/*.jar app.jar

# Run the worker
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","app.jar"]
