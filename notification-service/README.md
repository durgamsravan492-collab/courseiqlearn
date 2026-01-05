# Notification Service (local)

This README explains how to run the `notification-service` locally for development and basic testing.

Prerequisites
- Java 17
- Maven
- (Optional) Local Kafka broker if you want to test Kafka publishing

Run locally (H2 in-memory DB)
1. Build:
```
cd notification-service
mvn -DskipTests package
```
2. Run with local profile (it will use H2 in-memory database):
```
java -jar target/notification-service-1.0-SNAPSHOT.jar --spring.profiles.active=local
```

Configuration
- To enable SNS/SQS real calls, set the following properties (e.g., via environment variables or system properties):
  - notification.sns.topic-arn
  - notification.sqs.queue-url
- The AWS SDK DefaultCredentialsProvider is used. Set AWS credentials via environment variables, shared credentials file, or an EC2/IAM role.
- You can also set `aws.region` system property to override the default AWS region.

Endpoints
- POST /api/notifications/send
- POST /api/notifications/kafka
- POST /api/notifications/sns
- POST /api/notifications/sqs
- POST /api/notifications/dlq (save to DLQ)
- POST /api/notifications/dlq/replay/{id} (replay DLQ entry)

Notes
- SNS and SQS calls fall back to a stub if the corresponding properties are not set.
- DLQ entries are persisted via JPA into the configured datasource (H2 by default when using the `local` profile).


