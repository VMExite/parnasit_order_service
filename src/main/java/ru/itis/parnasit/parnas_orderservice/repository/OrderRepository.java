package ru.itis.parnasit.parnas_orderservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.itis.parnasit.parnas_orderservice.model.Order;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @Query("""
    select sum(oi.price) from Order o
    join o.items oi
    where o.customerName = :customerName
    """)
    Optional<BigDecimal> getTotalAmountByCustomerName(@Param("customerName") String customerName);
}
