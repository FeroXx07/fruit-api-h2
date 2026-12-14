
# syntax=docker/dockerfile:1

# ==================================================
# STAGE 1: BUILD
# ==================================================

# Use an image containing Maven and JDK 21.
# This stage provides all the tools needed to compile
# and package the Spring Boot application.
#
# "AS build" gives this stage a name so we can
# reference it later using COPY --from=build.
FROM maven:3.9-eclipse-temurin-21 AS build

# Set the working directory inside the container.
# All subsequent commands will execute from /app.
WORKDIR /app

# Copy Maven configuration files first.
# Keeping these separate from the source code allows
# Docker to reuse cached dependency layers when only
# application source files change.
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

# Download Maven dependencies before compiling.
#
# --mount=type=cache,target=/root/.m2
# Creates a persistent BuildKit cache for Maven's
# local repository. Downloaded dependencies can be
# reused across builds without being added to the
# Docker image layers.
#
# chmod +x mvnw
# Ensures the Maven wrapper script has execute permission.
#
# ./mvnw -B dependency:go-offline
# Downloads the dependencies declared by the project.
# -B enables Maven batch mode (non-interactive output).
RUN --mount=type=cache,target=/root/.m2 \
    chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copy the application source code.
# This instruction comes after dependency resolution
# to avoid downloading dependencies again when only
# Java source files change.
COPY src/ src/

# Compile, test (disabled here) and package the application.
#
# --mount=type=cache,target=/root/.m2
# Reuses the Maven dependency cache from the previous
# instruction.
#
# clean removes previous build output.
# package compiles the code and generates the executable JAR.
# -DskipTests skips test execution.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B clean package -DskipTests


# ==================================================
# STAGE 2: PRODUCTION
# ==================================================

# Start a completely new image containing only
# the Java 21 runtime environment (JRE).
#
# Maven, the JDK compiler and build dependencies
# from the previous stage are not included.
FROM eclipse-temurin:21-jre

# Set the working directory for the application.
WORKDIR /app

# Create a dedicated system group and user.
#
# Running the application as a non-root user reduces
# the privileges available to the application process.
#
# --system creates system accounts.
# --gid spring assigns the user to the spring group.
RUN groupadd --system spring && \
    useradd --system --gid spring spring

# Copy ONLY the generated executable JAR from the build stage.
#
# --from=build references the previous build stage.
# --chown=spring:spring assigns ownership of the copied
# file to the spring user and group.
#
# The Maven environment, source code and build tools
# are not copied into the production image.
COPY --from=build --chown=spring:spring \
    /app/target/*.jar app.jar

# Switch to the non-root user.
# All subsequent instructions and the application process
# run with the spring user's privileges.
USER spring:spring

# Document that the application listens on port 8080.
# This does not publish the port on the host machine.
EXPOSE 8080

# Define the command used to start the Spring Boot application.
#
# Exec form ensures Java runs as the main container process
# (PID 1), allowing Docker to deliver termination signals
# directly to the JVM.
ENTRYPOINT ["java", "-jar", "app.jar"]
