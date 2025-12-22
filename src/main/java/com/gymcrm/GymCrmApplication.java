package com.gymcrm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * Main Spring Boot application class for Gym CRM System.
 * Configures component scanning and entity scanning.
 */
@SpringBootApplication(scanBasePackages = {
        "com.gymcrm",
        "controller",
        "service",
        "dao",
        "facade",
        "config",
        "filter",
        "exception",
        "util",
        "storage"
})
@EntityScan(basePackages = "model")
public class GymCrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymCrmApplication.class, args);
    }
}
