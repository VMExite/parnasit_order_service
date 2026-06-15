package ru.itis.parnasit.parnas_orderservice.intagration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.itis.parnasit.parnas_orderservice.dto.RabbitEvent;
import ru.itis.parnasit.parnas_orderservice.model.Order;
import ru.itis.parnasit.parnas_orderservice.model.OrderItem;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;
import ru.itis.parnasit.parnas_orderservice.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class OrderCreationIntegrationTest {

    static final String CUSTOMER_NAME = "test";
    static final String QUEUE_NAME = "order.created.queue";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("orders")
            .withUsername("postgres")
            .withPassword("postgres");

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3-management")
            .withExposedPorts(5672, 15672);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);

        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.rabbitmq.listener.simple.auto-startup", () -> "false");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void setUp() {
        Order existing = Order.builder()
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.CREATED)
                .customerName(CUSTOMER_NAME)
                .build();

        OrderItem item = OrderItem.builder()
                .productName("Existing product")
                .price(new BigDecimal("250.00"))
                .quantity(1)
                .order(existing)
                .build();

        existing.setItems(List.of(item));
        orderRepository.save(existing);
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
    }

    @Test
    void shouldCreateOrderAndPublishEvent() throws Exception {
        String requestBody = """
                {
                    "customerName": "test",
                    "items": [
                        {"productName": "product1", "quantity": 2, "price": 100.00},
                        {"productName": "product2", "quantity": 1, "price": 50.00}
                    ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value(CUSTOMER_NAME))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn();

        String orderIdStr = JsonPath.parse(result.getResponse().getContentAsString())
                .read("$.id", String.class);
        UUID orderId = UUID.fromString(orderIdStr);

        Order savedOrder = orderRepository.findById(orderId).orElseThrow();
        assertThat(savedOrder.getCustomerName()).isEqualTo(CUSTOMER_NAME);

        RabbitEvent event = (RabbitEvent) rabbitTemplate.receiveAndConvert(QUEUE_NAME, 5000);
        assertThat(event).isNotNull();
        assertThat(event.orderId()).isEqualTo(orderId);
        assertThat(event.customerName()).isEqualTo(CUSTOMER_NAME);
        assertThat(event.totalAmount()).isEqualByComparingTo(new BigDecimal("400.00"));
    }
}
