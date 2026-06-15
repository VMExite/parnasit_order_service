package ru.itis.parnasit.parnas_orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record OrderItemRequest(
   @NotBlank String productName,
   @PositiveOrZero Integer quantity,
   @PositiveOrZero BigDecimal price
) {}
