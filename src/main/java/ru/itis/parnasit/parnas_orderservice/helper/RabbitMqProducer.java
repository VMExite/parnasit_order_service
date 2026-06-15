package ru.itis.parnasit.parnas_orderservice.helper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import ru.itis.parnasit.parnas_orderservice.dto.RabbitEvent;
import ru.itis.parnasit.parnas_orderservice.property.RabbitMqProperty;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMqProducer {
    private final RabbitTemplate template;
    private final RabbitMqProperty property;
    public void sendEventToOrderCreated(RabbitEvent e) {
        template.convertAndSend(
                property.getExchange(),
                property.getRoutingKey(),
                e
        );
        log.info("RABBITMQ EVENT: {}", e);
    }
}
