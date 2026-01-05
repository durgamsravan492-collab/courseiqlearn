package com.courseiqlearn.mapper;

import com.courseiqlearn.dto.OrderDTO;
import com.courseiqlearn.model.OrderEntity;

public class OrderMapper {
    public static OrderEntity toEntity(OrderDTO dto) {
        if (dto == null) return null;
        OrderEntity e = new OrderEntity();
        e.setId(dto.getId());
        e.setCustomerId(dto.getCustomerId());
        e.setAmount(dto.getAmount());
        e.setStatus(dto.getStatus());
        e.setCreatedAt(dto.getCreatedAt());
        return e;
    }

    public static OrderDTO fromEntity(OrderEntity e) {
        if (e == null) return null;
        OrderDTO dto = new OrderDTO();
        dto.setId(e.getId());
        dto.setCustomerId(e.getCustomerId());
        dto.setAmount(e.getAmount());
        dto.setStatus(e.getStatus());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
}

