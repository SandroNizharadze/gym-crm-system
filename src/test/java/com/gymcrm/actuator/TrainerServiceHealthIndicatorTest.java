package com.gymcrm.actuator;

import model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import service.TrainerService;

import java.util.Arrays;
import java.util.Collections;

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
        Trainer trainer1 = new Trainer();
        Trainer trainer2 = new Trainer();
        Trainer trainer3 = new Trainer();
        when(trainerService.getAllTrainers()).thenReturn(Arrays.asList(trainer1, trainer2, trainer3));

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals("TrainerService", health.getDetails().get("service"));
        assertEquals("Operational", health.getDetails().get("status"));
        assertEquals(3, health.getDetails().get("totalTrainers"));
    }

    @Test
    void health_WhenNoTrainers_ReturnsUpWithZeroCount() {
        // Given
        when(trainerService.getAllTrainers()).thenReturn(Collections.emptyList());

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals(0, health.getDetails().get("totalTrainers"));
    }

    @Test
    void health_WhenServiceThrowsException_ReturnsDown() {
        // Given
        RuntimeException exception = new RuntimeException("Database connection error");
        when(trainerService.getAllTrainers()).thenThrow(exception);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("TrainerService", health.getDetails().get("service"));
        assertEquals("Database connection error", health.getDetails().get("error"));
    }
}


