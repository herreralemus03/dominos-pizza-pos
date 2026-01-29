# Stage 1: Build with GraalVM Native Image
FROM ghcr.io/graalvm/native-image-community:17 AS builder

WORKDIR /build

# Install Maven
RUN microdnf install -y maven && microdnf clean all

# Copy pom files first for dependency caching
COPY pom.xml .
COPY app/pom.xml app/
COPY auth-module/pom.xml auth-module/
COPY catalogs-module/pom.xml catalogs-module/
COPY inventory-module/pom.xml inventory-module/
COPY orders-module/pom.xml orders-module/
COPY products-module/pom.xml products-module/
COPY users-module/pom.xml users-module/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY . .

# Build the native image
RUN mvn -pl app -am -Pnative package -DskipTests

# Stage 2: Minimal runtime image
FROM debian:bookworm-slim AS runtime

WORKDIR /app

# Install minimal dependencies for SQLite
RUN apt-get update && apt-get install -y --no-install-recommends \
    libsqlite3-0 \
    && rm -rf /var/lib/apt/lists/*

# Copy the native executable
COPY --from=builder /build/app/target/dominos-pizza-pos /app/dominos-pizza-pos

# Create data directory
RUN mkdir -p /app/data

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["/app/dominos-pizza-pos"]
