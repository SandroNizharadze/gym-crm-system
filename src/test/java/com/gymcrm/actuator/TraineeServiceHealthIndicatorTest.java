package com.gymcrm.actuator;

import model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import service.TraineeService;

import java.util.Arrays;
import java.util.Collections;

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
        Trainee trainee1 = new Trainee();
        Trainee trainee2 = new Trainee();
        when(traineeService.getAllTrainees()).thenReturn(Arrays.asList(trainee1, trainee2));

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals("TraineeService", health.getDetails().get("service"));
        assertEquals("Operational", health.getDetails().get("status"));
        assertEquals(2, health.getDetails().get("totalTrainees"));
    }

    @Test
    void health_WhenNoTrainees_ReturnsUpWithZeroCount() {
        // Given
        when(traineeService.getAllTrainees()).thenReturn(Collections.emptyList());

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals(0, health.getDetails().get("totalTrainees"));
    }

    @Test
    void health_WhenServiceThrowsException_ReturnsDown() {
        // Given
        RuntimeException exception = new RuntimeException("Service unavailable");
        when(traineeService.getAllTrainees()).thenThrow(exception);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TraineeService", health.getDetails().get("service"));
        assertEquals("Service unavailable", health.getDetails().get("error"));
    }
}


