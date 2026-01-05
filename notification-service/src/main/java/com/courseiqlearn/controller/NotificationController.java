package com.courseiqlearn.controller;

import com.courseiqlearn.dto.NotificationDTO;
import com.courseiqlearn.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public ResponseEntity<NotificationDTO> send(@Valid @RequestBody NotificationDTO dto) {
        NotificationDTO result = notificationService.send(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/kafka")
    public ResponseEntity<NotificationDTO> kafka(@Valid @RequestBody NotificationDTO dto) {
        NotificationDTO result = notificationService.publishToKafka(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sns")
    public ResponseEntity<NotificationDTO> sns(@Valid @RequestBody NotificationDTO dto) {
        NotificationDTO result = notificationService.publishToSns(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sqs")
    public ResponseEntity<NotificationDTO> sqs(@Valid @RequestBody NotificationDTO dto) {
        NotificationDTO result = notificationService.sendToSqs(dto);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dlq")
    public ResponseEntity<Void> dlq(@Valid @RequestBody NotificationDTO dto, @RequestParam(required = false) String reason) {
        notificationService.sendToDlq(dto, reason == null ? "manual" : reason);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/dlq/replay/{id}")
    public ResponseEntity<NotificationDTO> replayDlq(@PathVariable("id") String id) {
        NotificationDTO dto = notificationService.replayDlq(id);
        return ResponseEntity.ok(dto);
    }
}
