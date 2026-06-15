package ru.itis.parnasit.parnas_orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequest(
   @NotBlank String customerName,
   @NotEmpty List<OrderItemRequest> items
) {}
