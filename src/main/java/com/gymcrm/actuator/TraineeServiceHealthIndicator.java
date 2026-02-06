package com.gymcrm.actuator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import service.TraineeService;

/**
 * Custom health indicator for Trainee Service.
 * Verifies that the trainee service is operational.
 */
@Component("traineeServiceHealth")
public class TraineeServiceHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(TraineeServiceHealthIndicator.class);

    private final TraineeService traineeService;

    public TraineeServiceHealthIndicator(@Lazy TraineeService traineeService) {
        this.traineeService = traineeService;
    }

    @Override
    @Transactional(readOnly = true)
    public Health health() {
        logger.debug("Checking trainee service health...");

        try {
            boolean alive = traineeService.isAlive();

            if (alive) {
                logger.debug("Trainee service health check passed (lightweight ping)");
                return Health.up()
                        .withDetail("service", "TraineeService")
                        .withDetail("status", "Operational")
                        .build();
            } else {
                logger.warn("Trainee service health check reported not alive");
                return Health.down()
                        .withDetail("service", "TraineeService")
                        .withDetail("status", "Not alive")
                        .build();
            }
        } catch (Exception e) {
            logger.error("Trainee service health check failed", e);
            return Health.down()
                    .withDetail("service", "TraineeService")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
