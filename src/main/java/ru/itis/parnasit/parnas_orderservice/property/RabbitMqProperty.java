package ru.itis.parnasit.parnas_orderservice.property;

import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.rabbitmq")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class RabbitMqProperty {
    @NotBlank
    private String exchange;
    @NotBlank
    private String queue;
    @NotBlank
    private String routingKey;
}
