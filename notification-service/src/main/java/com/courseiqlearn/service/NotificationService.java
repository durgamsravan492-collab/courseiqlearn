package com.courseiqlearn.service;

import com.courseiqlearn.dto.NotificationDTO;

public interface NotificationService {
    NotificationDTO send(NotificationDTO dto);
    NotificationDTO publishToKafka(NotificationDTO dto);
    NotificationDTO publishToSns(NotificationDTO dto);
    NotificationDTO sendToSqs(NotificationDTO dto);
    void sendToDlq(NotificationDTO dto, String reason);
    NotificationDTO replayDlq(String dlqEntryId);
}
