package com.gymcrm.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import service.TraineeService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceHealthIndicatorTest {

    @Mock
    private TraineeService traineeService;

    private TraineeServiceHealthIndicator healthIndicator;

    @BeforeEach
    void setUp() {
        healthIndicator = new TraineeServiceHealthIndicator(traineeService);
    }

    @Test
    void health_WhenServiceOperational_ReturnsUp() {
        // Given
        when(traineeService.isAlive()).thenReturn(true);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals("TraineeService", health.getDetails().get("service"));
        assertEquals("Operational", health.getDetails().get("status"));
    }

    @Test
    void health_WhenServiceNotAlive_ReturnsDown() {
        // Given
        when(traineeService.isAlive()).thenReturn(false);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TraineeService", health.getDetails().get("service"));
        assertEquals("Not alive", health.getDetails().get("status"));
    }

    @Test
    void health_WhenServiceThrowsException_ReturnsDown() {
        // Given
        RuntimeException exception = new RuntimeException("Service unavailable");
        when(traineeService.isAlive()).thenThrow(exception);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TraineeService", health.getDetails().get("service"));
        assertEquals("Service unavailable", health.getDetails().get("error"));
    }
}
