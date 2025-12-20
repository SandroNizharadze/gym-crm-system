package com.gymcrm.actuator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import service.TrainerService;

/**
 * Custom health indicator for Trainer Service.
 * Verifies that the trainer service is operational.
 */
@Component("trainerServiceHealth")
public class TrainerServiceHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(TrainerServiceHealthIndicator.class);

    private final TrainerService trainerService;

    public TrainerServiceHealthIndicator(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    @Override
    @Transactional(readOnly = true)
    public Health health() {
        logger.debug("Checking trainer service health...");

        try {
            int trainerCount = trainerService.getAllTrainers().size();

            logger.debug("Trainer service health check passed. Total trainers: {}", trainerCount);

            return Health.up()
                    .withDetail("service", "TrainerService")
                    .withDetail("status", "Operational")
                    .withDetail("totalTrainers", trainerCount)
                    .build();
        } catch (Exception e) {
            logger.error("Trainer service health check failed", e);
            return Health.down()
                    .withDetail("service", "TrainerService")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
