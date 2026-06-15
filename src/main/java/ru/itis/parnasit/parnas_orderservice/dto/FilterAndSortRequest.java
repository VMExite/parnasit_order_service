package ru.itis.parnasit.parnas_orderservice.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import ru.itis.parnasit.parnas_orderservice.model.OrderSortType;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;

public record FilterAndSortRequest(
        @NotNull OrderStatus status,
        @PositiveOrZero Integer page,
        @Positive Integer size,
        @NotNull OrderSortType sort
        ) {}
