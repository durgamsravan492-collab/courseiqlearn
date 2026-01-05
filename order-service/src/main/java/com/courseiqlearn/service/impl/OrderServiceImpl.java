package com.courseiqlearn.service.impl;

import com.courseiqlearn.dto.OrderDTO;
import com.courseiqlearn.exception.OrderNotFoundException;
import com.courseiqlearn.mapper.OrderMapper;
import com.courseiqlearn.model.OrderEntity;
import com.courseiqlearn.repository.OrderRepository;
import com.courseiqlearn.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {
    private final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderDTO create(OrderDTO dto) {
        dto.setId(UUID.randomUUID().toString());
        dto.setCreatedAt(Instant.now());
        if (dto.getStatus() == null) dto.setStatus("NEW");
        OrderEntity e = OrderMapper.toEntity(dto);
        OrderEntity saved = orderRepository.save(e);
        log.info("Created order id={}", saved.getId());
        return OrderMapper.fromEntity(saved);
    }

    @Override
    public OrderDTO findById(String id) {
        Optional<OrderEntity> opt = orderRepository.findById(id);
        if (opt.isEmpty()) throw new OrderNotFoundException("Order not found: " + id);
        return OrderMapper.fromEntity(opt.get());
    }

    @Override
    public List<OrderDTO> findAll() {
        return orderRepository.findAll().stream().map(OrderMapper::fromEntity).collect(Collectors.toList());
    }

    @Override
    public OrderDTO cancel(String id) {
        Optional<OrderEntity> opt = orderRepository.findById(id);
        if (opt.isEmpty()) throw new OrderNotFoundException("Order not found: " + id);
        OrderEntity e = opt.get();
        e.setStatus("CANCELLED");
        OrderEntity saved = orderRepository.save(e);
        log.info("Cancelled order id={}", saved.getId());
        return OrderMapper.fromEntity(saved);
    }
}
