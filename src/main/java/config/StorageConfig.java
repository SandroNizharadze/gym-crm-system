package config;

import model.Trainee;
import model.Trainer;
import model.Training;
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
    @Bean(name = "traineeStorage")
    public Map<Long, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Bean for Trainer storage
     * @return Map to store Trainer entities
     */
    @Bean(name = "trainerStorage")
    public Map<Long, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    /**
     * Bean for Training storage
     * @return Map to store Training entities
     */
    @Bean(name = "trainingStorage")
    public Map<Long, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }
}

