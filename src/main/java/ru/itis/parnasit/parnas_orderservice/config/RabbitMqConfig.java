package ru.itis.parnasit.parnas_orderservice.config;

import lombok.AllArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.itis.parnasit.parnas_orderservice.property.RabbitMqProperty;

@Configuration
@AllArgsConstructor
public class RabbitMqConfig {
    private final RabbitMqProperty property;

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(property.getExchange());
    }

    @Bean
    public Queue queue() {
        return new Queue(property.getQueue());
    }

    @Bean
    public Binding orderCreatedBinding() {
        return BindingBuilder
                .bind(queue())
                .to(exchange())
                .with(property.getRoutingKey());
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.getJavaTypeMapper().addTrustedPackages("ru.itis.parnasit.parnas_orderservice.dto");
        return converter;
    }

    @Bean
    public RabbitTemplate template(ConnectionFactory factory) {
        RabbitTemplate template = new RabbitTemplate(factory);
        template.setMessageConverter(messageConverter());
        return template;
    }

}
