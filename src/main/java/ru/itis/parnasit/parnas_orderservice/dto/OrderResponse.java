package ru.itis.parnasit.parnas_orderservice.dto;

import ru.itis.parnasit.parnas_orderservice.model.OrderItem;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
   UUID id,
   String customerName,
   LocalDateTime orderDate,
   OrderStatus status,
   List<OrderItemResponse> items
) {}
