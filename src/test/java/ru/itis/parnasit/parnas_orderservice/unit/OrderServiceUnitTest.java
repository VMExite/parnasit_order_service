package ru.itis.parnasit.parnas_orderservice.unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.*;
import ru.itis.parnasit.parnas_orderservice.dto.*;
import ru.itis.parnasit.parnas_orderservice.exceptions.EntityNotFoundException;
import ru.itis.parnasit.parnas_orderservice.helper.RabbitMqProducer;
import ru.itis.parnasit.parnas_orderservice.mapper.OrderMapper;
import ru.itis.parnasit.parnas_orderservice.model.Order;
import ru.itis.parnasit.parnas_orderservice.model.OrderItem;
import ru.itis.parnasit.parnas_orderservice.model.OrderSortType;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;
import ru.itis.parnasit.parnas_orderservice.repository.OrderRepository;
import ru.itis.parnasit.parnas_orderservice.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper mapper;

    @Mock
    private RabbitMqProducer producer;

    @InjectMocks
    private OrderService orderService;

    private UUID testUuid;
    private Order testOrder;
    private OrderRequest testRequest;
    private OrderResponse testResponse;
    private OrderResponse testResponseWithItems;
    private List<OrderItem> testItems;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID();

        testItems = List.of(
                OrderItem.builder()
                        .orderItemId(1L)
                        .productName("product1")
                        .price(new BigDecimal("100.00"))
                        .quantity(2)
                        .build(),
                OrderItem.builder()
                        .orderItemId(2L)
                        .productName("product2")
                        .price(new BigDecimal("50.00"))
                        .quantity(1)
                        .build()
        );

        testOrder = Order.builder()
                .orderId(testUuid)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.CREATED)
                .customerName("test")
                .items(testItems)
                .build();

        List<OrderItemRequest> itemRequests = List.of(
                new OrderItemRequest("product1", 2, new BigDecimal("100.00")),
                new OrderItemRequest("product2", 1, new BigDecimal("50.00"))
        );
        List<OrderItemResponse> itemResponse = List.of(
                new OrderItemResponse(1L, "product1", 2, new BigDecimal("100.00")),
                new OrderItemResponse(2L, "product2", 1, new BigDecimal("50.00"))
        );
        testRequest = new OrderRequest("test", itemRequests);

        testResponse = new OrderResponse(testUuid, "test", LocalDateTime.now(),
                OrderStatus.CREATED, null);

        testResponseWithItems = new OrderResponse(testUuid, "test", LocalDateTime.now(),
                OrderStatus.CREATED, itemResponse);
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(mapper.toResponseWithItems(testOrder)).thenReturn(testResponseWithItems);
        when(orderRepository.getTotalAmountByCustomerName("test"))
                .thenReturn(Optional.of(new BigDecimal("250.00")));

        OrderResponse result = orderService.createOrder(testRequest);

        assertThat(result).isEqualTo(testResponseWithItems);
        verify(orderRepository).save(any(Order.class));

        ArgumentCaptor<RabbitEvent> captor = ArgumentCaptor.forClass(RabbitEvent.class);
        verify(producer, times(1)).sendEventToOrderCreated(captor.capture());

        RabbitEvent sentEvent = captor.getValue();
        assertThat(sentEvent.orderId()).isEqualTo(testUuid);
        assertThat(sentEvent.customerName()).isEqualTo("test");
        assertThat(sentEvent.totalAmount()).isEqualTo(new BigDecimal("250.00"));
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFoundForTotalAmount() {
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(orderRepository.getTotalAmountByCustomerName("test"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(testRequest))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("customer with name test not found");

        verify(orderRepository).save(any(Order.class));
        verify(producer, never()).sendEventToOrderCreated(any());
    }

    @Test
    void shouldGetFilteredAndSortedOrders() {
        FilterAndSortRequest filterRequest = new FilterAndSortRequest(
                OrderStatus.CREATED,
                0,
                10,
                OrderSortType.ORDER_DATE_DESC
        );

        Page<Order> orderPage = new PageImpl<>(List.of(testOrder));
        List<OrderResponse> expectedResponses = List.of(testResponse);

        when(orderRepository.findByStatus(eq(OrderStatus.CREATED), any(Pageable.class)))
                .thenReturn(orderPage);
        when(mapper.toResponse(testOrder)).thenReturn(testResponse);

        List<OrderResponse> result = orderService.getFilteredAndSortedOrders(filterRequest);

        assertThat(result).hasSize(1);
        assertThat(result).isEqualTo(expectedResponses);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findByStatus(eq(OrderStatus.CREATED), pageableCaptor.capture());

        Pageable capturedPageable = pageableCaptor.getValue();
        assertThat(capturedPageable.getPageNumber()).isEqualTo(0);
        assertThat(capturedPageable.getPageSize()).isEqualTo(10);
        assertThat(capturedPageable.getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "orderDate"));
    }

    @Test
    void shouldGetOrderByIdWithItems() throws EntityNotFoundException {
        when(orderRepository.findById(testUuid)).thenReturn(Optional.of(testOrder));
        when(mapper.toResponseWithItems(testOrder)).thenReturn(testResponseWithItems);

        OrderResponse result = orderService.getOrder(testUuid);

        assertThat(result).isEqualTo(testResponseWithItems);
        assertThat(result.items()).hasSize(2);
        verify(orderRepository).findById(testUuid);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFoundById() {
        when(orderRepository.findById(testUuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(testUuid))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("order not found");

        verify(orderRepository).findById(testUuid);
        verify(mapper, never()).toResponseWithItems(any());
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() throws EntityNotFoundException {
        OrderStatus newStatus = OrderStatus.CANCELED;
        Order updatedOrder = Order.builder()
                .orderId(testUuid)
                .orderDate(LocalDateTime.now())
                .status(newStatus)
                .customerName("test")
                .items(testItems)
                .build();

        OrderResponse expectedResponse = new OrderResponse(testUuid, "test", LocalDateTime.now(),
                newStatus, null);

        when(orderRepository.findById(testUuid)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);
        when(mapper.toResponse(updatedOrder)).thenReturn(expectedResponse);

        OrderResponse result = orderService.updateOrderStatus(testUuid, newStatus);

        assertThat(result.status()).isEqualTo(newStatus);
        verify(orderRepository).findById(testUuid);
        verify(orderRepository).save(testOrder);
        verify(mapper).toResponse(updatedOrder);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentOrder() {
        when(orderRepository.findById(testUuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrderStatus(testUuid, OrderStatus.CANCELED))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("order not found");

        verify(orderRepository).findById(testUuid);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldGetOrderTotalAmountSuccessfully() {
        String customerName = "test";
        BigDecimal expectedTotal = new BigDecimal("250.00");

        when(orderRepository.getTotalAmountByCustomerName(customerName))
                .thenReturn(Optional.of(expectedTotal));

        OrderTotalAmountResponse result = orderService.getOrderTotalAmount(customerName);

        assertThat(result.totalAmount()).isEqualTo(expectedTotal);
        verify(orderRepository).getTotalAmountByCustomerName(customerName);
    }

    @Test
    void shouldThrowExceptionWhenGetTotalAmountForNonExistentCustomer() {
        String customerName = "test2";

        when(orderRepository.getTotalAmountByCustomerName(customerName))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderTotalAmount(customerName))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("customer with name " + customerName + " not found");

        verify(orderRepository).getTotalAmountByCustomerName(customerName);
    }
}
