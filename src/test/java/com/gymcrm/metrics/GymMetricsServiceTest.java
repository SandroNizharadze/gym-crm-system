package com.gymcrm.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import model.Trainee;
import model.Trainer;
import model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.TraineeService;
import service.TrainerService;
import service.TrainingService;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymMetricsServiceTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    private MeterRegistry meterRegistry;
    private GymMetricsService metricsService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();

        // Setup lenient mock returns for gauge initialization (used by some tests)
        lenient().when(traineeService.getAllTrainees()).thenReturn(Collections.emptyList());
        lenient().when(trainerService.getAllTrainers()).thenReturn(Collections.emptyList());
        lenient().when(trainingService.getAllTrainings()).thenReturn(Collections.emptyList());

        metricsService = new GymMetricsService(meterRegistry, traineeService, trainerService, trainingService);
    }

    @Test
    void recordTraineeRegistration_IncrementsCounter() {
        // When
        metricsService.recordTraineeRegistration();
        metricsService.recordTraineeRegistration();

        // Then
        Counter counter = meterRegistry.find("gym.trainee.registrations").counter();
        assertNotNull(counter);
        assertEquals(2.0, counter.count(), 0.001);
    }

    @Test
    void recordTrainerRegistration_IncrementsCounter() {
        // When
        metricsService.recordTrainerRegistration();

        // Then
        Counter counter = meterRegistry.find("gym.trainer.registrations").counter();
        assertNotNull(counter);
        assertEquals(1.0, counter.count(), 0.001);
    }

    @Test
    void recordTrainingCreation_IncrementsCounter() {
        // When
        metricsService.recordTrainingCreation();
        metricsService.recordTrainingCreation();
        metricsService.recordTrainingCreation();

        // Then
        Counter counter = meterRegistry.find("gym.training.creations").counter();
        assertNotNull(counter);
        assertEquals(3.0, counter.count(), 0.001);
    }

    @Test
    void recordAuthenticationSuccess_IncrementsSuccessCounter() {
        // When
        metricsService.recordAuthenticationSuccess();

        // Then
        Counter counter = meterRegistry.find("gym.authentication.attempts")
                .tag("result", "success")
                .counter();
        assertNotNull(counter);
        assertEquals(1.0, counter.count(), 0.001);
    }

    @Test
    void recordAuthenticationFailure_IncrementsFailureCounter() {
        // When
        metricsService.recordAuthenticationFailure();
        metricsService.recordAuthenticationFailure();

        // Then
        Counter counter = meterRegistry.find("gym.authentication.attempts")
                .tag("result", "failure")
                .counter();
        assertNotNull(counter);
        assertEquals(2.0, counter.count(), 0.001);
    }

    @Test
    void getTraineeRegistrationTimer_ReturnsTimer() {
        // When
        Timer timer = metricsService.getTraineeRegistrationTimer();

        // Then
        assertNotNull(timer);
    }

    @Test
    void getTrainerRegistrationTimer_ReturnsTimer() {
        // When
        Timer timer = metricsService.getTrainerRegistrationTimer();

        // Then
        assertNotNull(timer);
    }

    @Test
    void getTrainingCreationTimer_ReturnsTimer() {
        // When
        Timer timer = metricsService.getTrainingCreationTimer();

        // Then
        assertNotNull(timer);
    }

    @Test
    void incrementAndDecrementActiveUsers_UpdatesGauge() {
        // When
        metricsService.incrementActiveUsers();
        metricsService.incrementActiveUsers();
        metricsService.decrementActiveUsers();

        // Then - gauge should be at 1
        Double gaugeValue = meterRegistry.find("gym.active.users").gauge().value();
        assertEquals(1.0, gaugeValue, 0.001);
    }

    @Test
    void totalTraineesGauge_ReflectsServiceCount() {
        // Given
        Trainee trainee1 = new Trainee();
        Trainee trainee2 = new Trainee();
        when(traineeService.getAllTrainees()).thenReturn(Arrays.asList(trainee1, trainee2));

        // When - force gauge evaluation
        Double gaugeValue = meterRegistry.find("gym.total.trainees").gauge().value();

        // Then
        assertEquals(2.0, gaugeValue, 0.001);
    }

    @Test
    void totalTrainersGauge_ReflectsServiceCount() {
        // Given
        Trainer trainer1 = new Trainer();
        when(trainerService.getAllTrainers()).thenReturn(Arrays.asList(trainer1));

        // When - force gauge evaluation
        Double gaugeValue = meterRegistry.find("gym.total.trainers").gauge().value();

        // Then
        assertEquals(1.0, gaugeValue, 0.001);
    }

    @Test
    void totalTrainingsGauge_ReflectsServiceCount() {
        // Given
        Training training1 = new Training();
        Training training2 = new Training();
        Training training3 = new Training();
        when(trainingService.getAllTrainings()).thenReturn(Arrays.asList(training1, training2, training3));

        // When - force gauge evaluation
        Double gaugeValue = meterRegistry.find("gym.total.trainings").gauge().value();

        // Then
        assertEquals(3.0, gaugeValue, 0.001);
    }
}
