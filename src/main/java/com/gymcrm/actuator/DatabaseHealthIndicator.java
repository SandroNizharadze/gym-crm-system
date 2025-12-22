package com.gymcrm.actuator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Custom health indicator for database connectivity.
 * Checks if the database connection is available and responsive.
 */
@Component("gymDatabase")
public class DatabaseHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthIndicator.class);

    private final DataSource dataSource;

    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        logger.debug("Checking database health...");
        
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(5)) {
                String databaseProductName = connection.getMetaData().getDatabaseProductName();
                String databaseVersion = connection.getMetaData().getDatabaseProductVersion();
                
                logger.debug("Database health check passed: {} {}", databaseProductName, databaseVersion);
                
                return Health.up()
                        .withDetail("database", databaseProductName)
                        .withDetail("version", databaseVersion)
                        .withDetail("status", "Connection is valid")
                        .build();
            } else {
                logger.warn("Database connection is not valid");
                return Health.down()
                        .withDetail("status", "Connection is not valid")
                        .build();
            }
        } catch (SQLException e) {
            logger.error("Database health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .withException(e)
                    .build();
        }
    }
}


