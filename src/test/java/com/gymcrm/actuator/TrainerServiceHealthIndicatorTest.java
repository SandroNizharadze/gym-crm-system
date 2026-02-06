package com.gymcrm.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import service.TrainerService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceHealthIndicatorTest {

    @Mock
    private TrainerService trainerService;

    private TrainerServiceHealthIndicator healthIndicator;

    @BeforeEach
    void setUp() {
        healthIndicator = new TrainerServiceHealthIndicator(trainerService);
    }

    @Test
    void health_WhenServiceOperational_ReturnsUp() {
        // Given
        when(trainerService.isAlive()).thenReturn(true);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals("TrainerService", health.getDetails().get("service"));
        assertEquals("Operational", health.getDetails().get("status"));
    }

    @Test
    void health_WhenServiceNotAlive_ReturnsDown() {
        // Given
        when(trainerService.isAlive()).thenReturn(false);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TrainerService", health.getDetails().get("service"));
        assertEquals("Not alive", health.getDetails().get("status"));
    }

    @Test
    void health_WhenServiceThrowsException_ReturnsDown() {
        // Given
        RuntimeException exception = new RuntimeException("Database connection error");
        when(trainerService.isAlive()).thenThrow(exception);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TrainerService", health.getDetails().get("service"));
        assertEquals("Database connection error", health.getDetails().get("error"));
    }
}
