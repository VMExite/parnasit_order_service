package ru.itis.parnasit.parnas_orderservice.dto;

public record ApiErrorResponse(
   Integer status,
   String message
) {}
