package ru.itis.parnasit.parnas_orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itis.parnasit.parnas_orderservice.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
