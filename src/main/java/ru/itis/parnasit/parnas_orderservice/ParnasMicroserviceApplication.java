package ru.itis.parnasit.parnas_orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ParnasMicroserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParnasMicroserviceApplication.class, args);
    }

}
