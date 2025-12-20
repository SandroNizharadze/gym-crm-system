package com.gymcrm.config;

import com.gymcrm.filter.AuthenticationFilter;
import com.gymcrm.metrics.GymMetricsService;
import filter.RequestLoggingFilter;
import filter.TransactionIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import service.TraineeService;
import service.TrainerService;

/**
 * Security configuration for the Gym CRM application.
 * Configures the authentication filter and other filters for API endpoints.
 */
@Configuration
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final GymMetricsService metricsService;

    public SecurityConfig(TraineeService traineeService,
            TrainerService trainerService,
            GymMetricsService metricsService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.metricsService = metricsService;
    }

    /**
     * Transaction ID filter - generates unique transaction IDs for request tracing.
     * This filter has the highest priority (order 0).
     */
    @Bean
    public FilterRegistrationBean<TransactionIdFilter> transactionIdFilter() {
        logger.info("Registering transaction ID filter...");

        FilterRegistrationBean<TransactionIdFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TransactionIdFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(0);

        logger.info("Transaction ID filter registered");
        return registrationBean;
    }

    /**
     * Request logging filter - logs incoming requests and responses.
     * This filter runs after transaction ID filter (order 1).
     */
    @Bean
    public FilterRegistrationBean<RequestLoggingFilter> requestLoggingFilter() {
        logger.info("Registering request logging filter...");

        FilterRegistrationBean<RequestLoggingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestLoggingFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(1);

        logger.info("Request logging filter registered");
        return registrationBean;
    }

    /**
     * Authentication filter - validates user credentials.
     * This filter runs after logging filter (order 2) and only for /api/*
     * endpoints.
     */
    @Bean
    public FilterRegistrationBean<AuthenticationFilter> authenticationFilter() {
        logger.info("Registering authentication filter...");

        FilterRegistrationBean<AuthenticationFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new AuthenticationFilter(traineeService, trainerService, metricsService));
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(2);

        logger.info("Authentication filter registered for /api/* endpoints");
        return registrationBean;
    }
}
