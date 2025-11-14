package config;

import model.Trainee;
import model.Trainer;
import model.Training;
import model.TrainingType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration class for Storage beans.
 * Each Map is configured as a separate Spring bean for better modularity and
 * testability.
 */
@Configuration
public class StorageConfig {

    /**
     * Bean for Trainee storage
     * @return Map to store Trainee entities
     */
    @Bean()
    public Map<Long, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Bean for Trainer storage
     * @return Map to store Trainer entities
     */
    @Bean()
    public Map<Long, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Bean for Training storage
     * @return Map to store Training entities
     */
    @Bean()
    public Map<Long, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Bean for TrainingType storage
     * @return Map to store TrainingType entities
     */
    @Bean()
    public Map<Long, TrainingType> trainingTypeStorage() {
        return new ConcurrentHashMap<>();
    }
}

