# Stage 1: Build the Java project using Gradle
FROM gradle:jdk22 AS build-stage

WORKDIR /app

COPY . .

RUN gradle clean -x jacocoTestReport -x pmdMain -x pmdTest build

# Stage 2: Prepare the WildFly deployment
FROM quay.io/wildfly/wildfly:latest

# Copy the WAR file from the build stage into WildFly's deployment directory
COPY --from=build-stage /app/build/libs/*.war /opt/jboss/wildfly/standalone/deployments/

# Expose default WildFly ports
EXPOSE 8080

# Run WildFly
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0"]
