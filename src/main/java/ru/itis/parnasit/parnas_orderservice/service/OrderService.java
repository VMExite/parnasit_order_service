package ru.itis.parnasit.parnas_orderservice.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.itis.parnasit.parnas_orderservice.dto.*;
import ru.itis.parnasit.parnas_orderservice.exceptions.EntityNotFoundException;
import ru.itis.parnasit.parnas_orderservice.helper.RabbitMqProducer;
import ru.itis.parnasit.parnas_orderservice.mapper.OrderMapper;
import ru.itis.parnasit.parnas_orderservice.model.Order;
import ru.itis.parnasit.parnas_orderservice.model.OrderItem;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;
import ru.itis.parnasit.parnas_orderservice.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper mapper;
    private final RabbitMqProducer producer;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = Order.builder()
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.CREATED)
                .customerName(request.customerName())
                .build();

        List<OrderItem> items = new ArrayList<>();
        request.items().forEach(i -> {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productName(i.productName())
                    .price(i.price())
                    .quantity(i.quantity())
                    .build();
            items.add(item);
        });

        order.setItems(items);
        Order saved = orderRepository.save(order);

        OrderTotalAmountResponse totalAmount = getOrderTotalAmount(saved.getCustomerName());
        producer.sendEventToOrderCreated(new RabbitEvent(
                saved.getOrderId(),
                saved.getCustomerName(),
                totalAmount.totalAmount())
        );

        return mapper.toResponseWithItems(saved);
    }

    public List<OrderResponse> getFilteredAndSortedOrders(FilterAndSortRequest request) {
        Sort sort = request.sort().toSort();
        Pageable pageable = PageRequest.of(request.page(), request.size(), sort);

        Page<Order> ordersPage = orderRepository.findByStatus(request.status(), pageable);
        return ordersPage.stream().map(mapper::toResponse).toList();
    }

    public OrderResponse getOrder(UUID uuid) throws EntityNotFoundException {
        Order order = orderRepository.findById(uuid)
                .orElseThrow(() -> new EntityNotFoundException("order not found"));
        return mapper.toResponseWithItems(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID uuid, OrderStatus status) throws EntityNotFoundException {
        Order order = orderRepository.findById(uuid)
                .orElseThrow(() -> new EntityNotFoundException("order not found"));
        order.setStatus(status);

        Order saved = orderRepository.save(order);
        return mapper.toResponse(saved);
    }

    public OrderTotalAmountResponse getOrderTotalAmount(String customerName) {
        BigDecimal totalAmount = orderRepository.getTotalAmountByCustomerName(customerName)
            .orElseThrow(() ->
                    new EntityNotFoundException(
                            String.format("customer with name %s not found", customerName))
            );
        return new OrderTotalAmountResponse(totalAmount);
    }

}
