package com.gymcrm;

import config.HibernateConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * Main Spring Boot application class for Gym CRM System.
 * Configures component scanning and entity scanning.
 *
 * Note: @ComponentScan here replaces the scanBasePackages
 * from @SpringBootApplication,
 * so ALL base packages must be listed explicitly. HibernateConfig is excluded
 * because
 * Spring Boot JPA auto-configuration provides the DataSource and
 * EntityManagerFactory;
 * JpaConfig (in the "config" package) unwraps the SessionFactory from it.
 */
@SpringBootApplication
@ComponentScan(basePackages = {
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
}, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = HibernateConfig.class))
@EntityScan(basePackages = "model")
public class GymCrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(GymCrmApplication.class, args);
    }
}
