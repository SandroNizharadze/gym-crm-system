package com.gymcrm.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import service.TraineeService;
import service.TrainerService;
import service.TrainingService;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service for managing custom Prometheus metrics for the Gym CRM application.
 * Provides counters, gauges, and timers for monitoring application performance.
 */
@Service
public class GymMetricsService {

    private static final Logger logger = LoggerFactory.getLogger(GymMetricsService.class);

    private final Counter traineeRegistrationCounter;
    private final Counter trainerRegistrationCounter;
    private final Counter trainingCreationCounter;
    private final Counter authenticationSuccessCounter;
    private final Counter authenticationFailureCounter;

    private final Timer traineeRegistrationTimer;
    private final Timer trainerRegistrationTimer;
    private final Timer trainingCreationTimer;

    private final AtomicInteger activeUsersGauge;

    public GymMetricsService(MeterRegistry meterRegistry,
            TraineeService traineeService,
            TrainerService trainerService,
            TrainingService trainingService) {

        logger.info("Initializing Gym CRM metrics...");

        // Registration Counters
        this.traineeRegistrationCounter = Counter.builder("gym.trainee.registrations")
                .description("Total number of trainee registrations")
                .tag("type", "trainee")
                .register(meterRegistry);

        this.trainerRegistrationCounter = Counter.builder("gym.trainer.registrations")
                .description("Total number of trainer registrations")
                .tag("type", "trainer")
                .register(meterRegistry);

        this.trainingCreationCounter = Counter.builder("gym.training.creations")
                .description("Total number of training sessions created")
                .register(meterRegistry);

        // Authentication Counters
        this.authenticationSuccessCounter = Counter.builder("gym.authentication.attempts")
                .description("Total number of authentication attempts")
                .tag("result", "success")
                .register(meterRegistry);

        this.authenticationFailureCounter = Counter.builder("gym.authentication.attempts")
                .description("Total number of authentication attempts")
                .tag("result", "failure")
                .register(meterRegistry);

        // Registration Timers
        this.traineeRegistrationTimer = Timer.builder("gym.trainee.registration.time")
                .description("Time taken to register a trainee")
                .register(meterRegistry);

        this.trainerRegistrationTimer = Timer.builder("gym.trainer.registration.time")
                .description("Time taken to register a trainer")
                .register(meterRegistry);

        this.trainingCreationTimer = Timer.builder("gym.training.creation.time")
                .description("Time taken to create a training session")
                .register(meterRegistry);

        // Active Users Gauge
        this.activeUsersGauge = new AtomicInteger(0);
        Gauge.builder("gym.active.users", activeUsersGauge, AtomicInteger::get)
                .description("Number of currently active users")
                .register(meterRegistry);

        // Total Trainees Gauge
        Gauge.builder("gym.total.trainees", traineeService, service -> service.getAllTrainees().size())
                .description("Total number of trainees in the system")
                .register(meterRegistry);

        // Total Trainers Gauge
        Gauge.builder("gym.total.trainers", trainerService, service -> service.getAllTrainers().size())
                .description("Total number of trainers in the system")
                .register(meterRegistry);

        // Total Trainings Gauge
        Gauge.builder("gym.total.trainings", trainingService, service -> service.getAllTrainings().size())
                .description("Total number of training sessions in the system")
                .register(meterRegistry);

        logger.info("Gym CRM metrics initialized successfully");
    }

    /**
     * Record a trainee registration.
     */
    public void recordTraineeRegistration() {
        traineeRegistrationCounter.increment();
        logger.debug("Trainee registration counter incremented");
    }

    /**
     * Record a trainer registration.
     */
    public void recordTrainerRegistration() {
        trainerRegistrationCounter.increment();
        logger.debug("Trainer registration counter incremented");
    }

    /**
     * Record a training creation.
     */
    public void recordTrainingCreation() {
        trainingCreationCounter.increment();
        logger.debug("Training creation counter incremented");
    }

    /**
     * Record a successful authentication.
     */
    public void recordAuthenticationSuccess() {
        authenticationSuccessCounter.increment();
        logger.debug("Authentication success counter incremented");
    }

    /**
     * Record a failed authentication.
     */
    public void recordAuthenticationFailure() {
        authenticationFailureCounter.increment();
        logger.debug("Authentication failure counter incremented");
    }

    /**
     * Get the timer for trainee registration.
     */
    public Timer getTraineeRegistrationTimer() {
        return traineeRegistrationTimer;
    }

    /**
     * Get the timer for trainer registration.
     */
    public Timer getTrainerRegistrationTimer() {
        return trainerRegistrationTimer;
    }

    /**
     * Get the timer for training creation.
     */
    public Timer getTrainingCreationTimer() {
        return trainingCreationTimer;
    }

    /**
     * Increment active users count.
     */
    public void incrementActiveUsers() {
        activeUsersGauge.incrementAndGet();
        logger.debug("Active users incremented to {}", activeUsersGauge.get());
    }

    /**
     * Decrement active users count.
     */
    public void decrementActiveUsers() {
        activeUsersGauge.decrementAndGet();
        logger.debug("Active users decremented to {}", activeUsersGauge.get());
    }
}

