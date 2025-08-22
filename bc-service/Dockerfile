# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy the built jar from builder stage
# For Gradle:
#COPY --from=builder /app/build/libs/*.jar app.jar
COPY /build/libs/*.jar app.jar

#EXPOSE 7001

ENTRYPOINT exec java ${JAVA_OPTS} -jar app.jar