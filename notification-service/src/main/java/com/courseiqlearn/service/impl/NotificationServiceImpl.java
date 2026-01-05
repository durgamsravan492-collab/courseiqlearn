package com.courseiqlearn.service.impl;

import com.courseiqlearn.dto.NotificationDTO;
import com.courseiqlearn.dlq.DlqEntry;
import com.courseiqlearn.dlq.DlqRepository;
import com.courseiqlearn.exception.NotificationException;
import com.courseiqlearn.exception.ResourceNotFoundException;
import com.courseiqlearn.service.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {
    private final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final SnsClient snsClient;
    private final SqsClient sqsClient;
    private final DlqRepository dlqRepository;
    private final ObjectMapper objectMapper;

    @Value("${notification.sns.topic-arn:}")
    private String snsTopicArn;

    @Value("${notification.sqs.queue-url:}")
    private String sqsQueueUrl;

    public NotificationServiceImpl(KafkaTemplate<String, String> kafkaTemplate,
                                   SnsClient snsClient,
                                   SqsClient sqsClient,
                                   DlqRepository dlqRepository,
                                   ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.snsClient = snsClient;
        this.sqsClient = sqsClient;
        this.dlqRepository = dlqRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public NotificationDTO send(NotificationDTO dto) {
        if (dto.getChannel() == null) dto.setChannel("KAFKA");
        dto.setId(UUID.randomUUID().toString());
        dto.setCreatedAt(Instant.now());
        switch (dto.getChannel().toUpperCase()) {
            case "KAFKA": return publishToKafka(dto);
            case "SNS": return publishToSns(dto);
            case "SQS": return sendToSqs(dto);
            default: return publishToKafka(dto);
        }
    }

    @Override
    @Retryable(include = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public NotificationDTO publishToKafka(NotificationDTO dto) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            kafkaTemplate.send("notifications", dto.getId(), payload);
            log.info("Published to Kafka id={}", dto.getId());
            return dto;
        } catch (JsonProcessingException e) {
            // do not retry JSON serialization failures
            sendToDlq(dto, "json_serialization_failed");
            throw new NotificationException("Failed to serialize DTO to JSON", e);
        } catch (Exception e) {
            log.warn("Transient error publishing to Kafka, will retry if attempts remain", e);
            throw e;
        }
    }

    @Override
    @Retryable(include = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public NotificationDTO publishToSns(NotificationDTO dto) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            if (snsTopicArn == null || snsTopicArn.isBlank()) {
                log.warn("SNS topic ARN not configured; skipping real publish and using stub");
                log.info("(stub) Published to SNS id={} payloadLen={}", dto.getId(), payload.length());
                return dto;
            }

            PublishRequest req = PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .message(payload)
                    .build();
            PublishResponse resp = snsClient.publish(req);
            log.info("Published to SNS id={} messageId={}", dto.getId(), resp.messageId());
            return dto;
        } catch (JsonProcessingException e) {
            // do not retry JSON issues
            sendToDlq(dto, "json_serialization_failed");
            throw new NotificationException("Failed to serialize DTO to JSON", e);
        } catch (Exception e) {
            log.warn("Transient error publishing to SNS, will retry if attempts remain", e);
            throw e;
        }
    }

    @Override
    @Retryable(include = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public NotificationDTO sendToSqs(NotificationDTO dto) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            if (sqsQueueUrl == null || sqsQueueUrl.isBlank()) {
                log.warn("SQS queue URL not configured; skipping real send and using stub");
                log.info("(stub) Sent to SQS id={} payloadLen={}", dto.getId(), payload.length());
                return dto;
            }

            SendMessageRequest.Builder reqBuilder = SendMessageRequest.builder()
                    .queueUrl(sqsQueueUrl)
                    .messageBody(payload);

            // Only set FIFO-specific fields when queue url indicates a FIFO queue
            if (sqsQueueUrl.endsWith(".fifo")) {
                reqBuilder.messageGroupId(dto.getChannel() != null ? dto.getChannel() : "default")
                        .messageDeduplicationId(dto.getId());
            }

            SendMessageRequest req = reqBuilder.build();
            SendMessageResponse resp = sqsClient.sendMessage(req);
            log.info("Sent to SQS id={} messageId={}", dto.getId(), resp.messageId());
            return dto;
        } catch (JsonProcessingException e) {
            // do not retry JSON serialization failures
            sendToDlq(dto, "json_serialization_failed");
            throw new NotificationException("Failed to serialize DTO to JSON", e);
        } catch (Exception e) {
            log.warn("Transient error sending to SQS, will retry if attempts remain", e);
            throw e;
        }
    }

    @Recover
    public NotificationDTO recoverFromFailure(Exception e, NotificationDTO dto) {
        // Called when retries are exhausted; persist to DLQ and rethrow a NotificationException
        sendToDlq(dto, "retries_exhausted");
        throw new NotificationException("Retries exhausted and message saved to DLQ", e);
    }

    @Override
    public void sendToDlq(NotificationDTO dto, String reason) {
        try {
            DlqEntry e = new DlqEntry();
            e.setId(dto.getId() == null ? UUID.randomUUID().toString() : dto.getId());
            e.setPayload(objectMapper.writeValueAsString(dto));
            e.setReason(reason);
            e.setCreatedAt(Instant.now());
            dlqRepository.save(e);
            log.warn("Saved to DLQ id={} reason={}", e.getId(), reason);
        } catch (JsonProcessingException ex) {
            log.error("Failed to persist DLQ entry", ex);
        }
    }

    @Override
    public NotificationDTO replayDlq(String dlqEntryId) {
        Optional<DlqEntry> opt = dlqRepository.findById(dlqEntryId);
        if (opt.isEmpty()) {
            throw new ResourceNotFoundException("DLQ entry not found: " + dlqEntryId);
        }
        DlqEntry entry = opt.get();
        try {
            NotificationDTO dto = objectMapper.readValue(entry.getPayload(), NotificationDTO.class);
            // Try to resend using existing send() which will set new timestamps and id
            NotificationDTO result = send(dto);
            // Remove the DLQ entry on success
            dlqRepository.deleteById(dlqEntryId);
            log.info("Replayed DLQ entry id={}", dlqEntryId);
            return result;
        } catch (JsonProcessingException e) {
            throw new NotificationException("Failed to deserialize DLQ payload", e);
        } catch (Exception e) {
            throw new NotificationException("Failed to replay DLQ entry", e);
        }
    }
}
