package ru.itis.parnasit.parnas_orderservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.itis.parnasit.parnas_orderservice.dto.OrderItemResponse;
import ru.itis.parnasit.parnas_orderservice.dto.OrderResponse;
import ru.itis.parnasit.parnas_orderservice.model.Order;
import ru.itis.parnasit.parnas_orderservice.model.OrderItem;


@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(source = "orderId", target = "id")
    @Mapping(target = "items", ignore = true)
    OrderResponse toResponse(Order order);

    @Mapping(source = "orderId", target = "id")
    OrderResponse toResponseWithItems(Order order);

    @Mapping(source = "orderItemId", target = "id")
    OrderItemResponse toResponse(OrderItem orderItem);

}
