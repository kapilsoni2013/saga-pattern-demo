package com.example.saga;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SagaPatternApplication {
    public static void main(String[] args) {
        SpringApplication.run(SagaPatternApplication.class, args);
    }
}