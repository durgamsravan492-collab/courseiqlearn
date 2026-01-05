package com.courseiqlearn.service;

import com.courseiqlearn.dto.OrderDTO;

import java.util.List;

public interface OrderService {
    OrderDTO create(OrderDTO dto);
    OrderDTO findById(String id);
    List<OrderDTO> findAll();
    OrderDTO cancel(String id);
}

