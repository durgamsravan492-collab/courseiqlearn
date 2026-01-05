package com.courseiqlearn.mapper;

import com.courseiqlearn.dto.NotificationDTO;
import com.courseiqlearn.model.NotificationEntity;

public class NotificationMapper {
    public static NotificationEntity toEntity(NotificationDTO dto) {
        if (dto == null) return null;
        NotificationEntity e = new NotificationEntity();
        e.setId(dto.getId());
        e.setRecipient(dto.getRecipient());
        e.setMessage(dto.getMessage());
        e.setChannel(dto.getChannel());
        e.setCreatedAt(dto.getCreatedAt());
        return e;
    }

    public static NotificationDTO fromEntity(NotificationEntity e) {
        if (e == null) return null;
        NotificationDTO dto = new NotificationDTO();
        dto.setId(e.getId());
        dto.setRecipient(e.getRecipient());
        dto.setMessage(e.getMessage());
        dto.setChannel(e.getChannel());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
}

