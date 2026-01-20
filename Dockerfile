FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/kafka-smoke-test-0.0.1.jar app.jar

# These will be provided by ECS env vars
ENV KAFKA_BOOTSTRAP_BROKERS=""
ENV APP_TOPIC="outbox.events.test"
ENV APP_GROUP="msk-smoke-test-group"

# Spring Kafka IAM auth (these are the critical MSK IAM properties)
# Let Spring read it directly from ECS env
# (no indirection, no shell expansion)
ENV SPRING_KAFKA_BOOTSTRAP_SERVERS=""

ENV SPRING_KAFKA_PROPERTIES_SECURITY_PROTOCOL="SASL_SSL"
ENV SPRING_KAFKA_PROPERTIES_SASL_MECHANISM="AWS_MSK_IAM"
ENV SPRING_KAFKA_PROPERTIES_SASL_JAAS_CONFIG="software.amazon.msk.auth.iam.IAMLoginModule required;"
ENV SPRING_KAFKA_PROPERTIES_SASL_CLIENT_CALLBACK_HANDLER_CLASS="software.amazon.msk.auth.iam.IAMClientCallbackHandler"
ENV SPRING_KAFKA_CONSUMER_AUTO_OFFSET_RESET="earliest"

ENTRYPOINT ["java","-jar","/app/app.jar"]
