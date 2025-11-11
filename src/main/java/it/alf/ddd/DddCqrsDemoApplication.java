package it.alf.ddd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot application entry point for the DDD + CQRS demo.
 */
@SpringBootApplication
public class DddCqrsDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DddCqrsDemoApplication.class, args);
    }
}
