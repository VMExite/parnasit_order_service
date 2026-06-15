package ru.itis.parnasit.parnas_orderservice.model;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;

@AllArgsConstructor
public enum OrderSortType {
    CUSTOMER_NAME_ASC(Sort.Direction.ASC, "customerName"),
    CUSTOMER_NAME_DESC(Sort.Direction.DESC, "customerName"),
    ORDER_DATE_ASC(Sort.Direction.ASC, "orderDate"),
    ORDER_DATE_DESC(Sort.Direction.DESC, "orderDate");


    private final Sort.Direction direction;
    private final String property;

    public Sort toSort() {
        return Sort.by(direction, property);
    }
}

