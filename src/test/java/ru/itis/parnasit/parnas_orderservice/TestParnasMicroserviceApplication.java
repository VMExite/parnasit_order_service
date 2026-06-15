package ru.itis.parnasit.parnas_orderservice;

import org.springframework.boot.SpringApplication;

public class TestParnasMicroserviceApplication {

    public static void main(String[] args) {
        SpringApplication.from(ParnasMicroserviceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
