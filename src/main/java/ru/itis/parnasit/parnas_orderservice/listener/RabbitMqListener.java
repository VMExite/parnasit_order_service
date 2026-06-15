package ru.itis.parnasit.parnas_orderservice.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.itis.parnasit.parnas_orderservice.dto.RabbitEvent;
import ru.itis.parnasit.parnas_orderservice.model.OrderStatus;
import ru.itis.parnasit.parnas_orderservice.service.OrderService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMqListener {
    private final OrderService orderService;

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void listenOrderCreated(RabbitEvent event) {
        orderService.updateOrderStatus(event.orderId(), OrderStatus.PROCESSING);
        log.info("RABBITMQ change order status to PROCESSING");
    }
}
