package ru.itis.parnasit.parnas_orderservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RabbitEvent(
        UUID orderId,
        String customerName,
        BigDecimal totalAmount
) {}
