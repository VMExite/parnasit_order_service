package ru.itis.parnasit.parnas_orderservice.dto;

import jakarta.validation.constraints.NotNull;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus status
) {}
