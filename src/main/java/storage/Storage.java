package storage;

import model.Trainee;
import model.Trainer;
import model.Training;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import service.TraineeService;
import service.TrainerService;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory storage for all entities using separate namespaces
 * Each Map is injected as a separate Spring bean for better modularity
 */
@Component
public class Storage {
    private static final Logger logger = LoggerFactory.getLogger(Storage.class);

    // Separate storage maps for each entity type (injected as beans)
    private final Map<Long, Trainee> traineeStorage;
    private final Map<Long, Trainer> trainerStorage;
    private final Map<Long, Training> trainingStorage;
    private final Map<Long, TrainingType> trainingTypeStorage;

    // ID generators for each entity
    private final AtomicLong traineeIdGenerator = new AtomicLong(1);
    private final AtomicLong trainerIdGenerator = new AtomicLong(1);
    private final AtomicLong trainingIdGenerator = new AtomicLong(1);
    private final AtomicLong trainingTypeIdGenerator = new AtomicLong(1);

    @Value("${app.storage.data-file}")
    private Resource dataFile;

    // Lazy injection to avoid circular dependency during bean creation
    @Lazy
    @Autowired
    private TraineeService traineeService;

    @Lazy
    @Autowired
    private TrainerService trainerService;

    /**
     * Constructor with dependency injection for storage maps
     * Each Map is a separate Spring bean as per task requirements
     */
    @Autowired
    public Storage(
            Map<Long, Trainee> traineeStorage,
            Map<Long, Trainer> trainerStorage,
            Map<Long, Training> trainingStorage,
            Map<Long, TrainingType> trainingTypeStorage) {
        this.traineeStorage = traineeStorage;
        this.trainerStorage = trainerStorage;
        this.trainingStorage = trainingStorage;
        this.trainingTypeStorage = trainingTypeStorage;
        logger.info("Storage initialized with separate Map beans");
    }

    /**
     * Initialize storage with data from file after bean construction.
     * Note: Disabled for database-backed version. Data initialization is handled by
     * DataInitializer.
     */
    // @PostConstruct - Disabled to avoid circular dependencies with database-backed
    // services
    public void init() {
        logger.info("Initializing storage from data file...");

        // Initialize default training types
        initializeDefaultTrainingTypes();

        if (dataFile != null && dataFile.exists()) {
            try {
                loadDataFromFile();
                logger.info(
                        "Storage initialized successfully. Trainees: {}, Trainers: {}, Trainings: {}, TrainingTypes: {}",
                        traineeStorage.size(), trainerStorage.size(), trainingStorage.size(),
                        trainingTypeStorage.size());
            } catch (IOException e) {
                logger.error("Failed to load data from file: {}", e.getMessage(), e);
            }
        } else {
            logger.warn("Data file not found or not configured. Starting with empty storage.");
        }
    }

    /**
     * Initialize default training types
     */
    private void initializeDefaultTrainingTypes() {
        createDefaultTrainingType("Yoga");
        createDefaultTrainingType("Cardio");
        createDefaultTrainingType("Strength Training");
        createDefaultTrainingType("CrossFit");
        createDefaultTrainingType("Pilates");
        createDefaultTrainingType("General Fitness");
        logger.info("Initialized {} default training types", trainingTypeStorage.size());
    }

    private void createDefaultTrainingType(String name) {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(trainingTypeIdGenerator.getAndIncrement());
        trainingType.setTrainingTypeName(name);
        trainingTypeStorage.put(trainingType.getId(), trainingType);
    }

    /**
     * Load initial data from file
     * Expected format: TYPE,field1,field2,field3,...
     * TRAINEE,firstName,lastName,dateOfBirth,address
     * TRAINER,firstName,lastName,specialization
     * TRAINING,traineeId,trainerId,trainingName,trainingType,trainingDate,duration
     */
    private void loadDataFromFile() throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(dataFile.getInputStream()))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Skip empty lines and comments
                }

                try {
                    parseLine(line);
                } catch (Exception e) {
                    logger.error("Error parsing line {}: {} - {}", lineNumber, line, e.getMessage());
                }
            }
        }
    }

    private void parseLine(String line) {
        String[] parts = line.split(",");
        if (parts.length == 0) {
            return;
        }

        String type = parts[0].trim().toUpperCase();

        switch (type) {
            case "TRAINEE":
                if (parts.length >= 5) {
                    createTraineeFromData(parts);
                }
                break;
            case "TRAINER":
                if (parts.length >= 4) {
                    createTrainerFromData(parts);
                }
                break;
            case "TRAINING":
                if (parts.length >= 7) {
                    createTrainingFromData(parts);
                }
                break;
            default:
                logger.warn("Unknown entity type: {}", type);
        }
    }

    private void createTraineeFromData(String[] parts) {
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        LocalDate dateOfBirth = LocalDate.parse(parts[3].trim());
        String address = parts[4].trim();

        // Delegate to TraineeService - it handles username/password generation
        traineeService.createTrainee(firstName, lastName, dateOfBirth, address, true);

        logger.debug("Loaded trainee: {} {}", firstName, lastName);
    }

    private void createTrainerFromData(String[] parts) {
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        String specialization = parts[3].trim();

        // Delegate to TrainerService - it handles username/password generation
        trainerService.createTrainer(firstName, lastName, specialization, true);

        logger.debug("Loaded trainer: {} {}", firstName, lastName);
    }

    private void createTrainingFromData(String[] parts) {
        Long traineeId = Long.parseLong(parts[1].trim());
        Long trainerId = Long.parseLong(parts[2].trim());
        String trainingName = parts[3].trim();
        String trainingTypeName = parts[4].trim();
        LocalDate trainingDate = LocalDate.parse(parts[5].trim());
        Integer duration = Integer.parseInt(parts[6].trim());

        // Find or create training type
        TrainingType trainingType = trainingTypeStorage.values().stream()
                .filter(type -> type.getTrainingTypeName().equals(trainingTypeName))
                .findFirst()
                .orElseGet(() -> {
                    TrainingType newType = new TrainingType();
                    newType.setId(trainingTypeIdGenerator.getAndIncrement());
                    newType.setTrainingTypeName(trainingTypeName);
                    trainingTypeStorage.put(newType.getId(), newType);
                    return newType;
                });

        Training training = new Training(
                trainingIdGenerator.getAndIncrement(),
                traineeId,
                trainerId,
                trainingName,
                trainingType,
                trainingDate,
                duration);
        trainingStorage.put(training.getId(), training);

        logger.debug("Loaded training: {}", trainingName);
    }

    // ==================== Trainee Storage Methods ====================

    public Map<Long, Trainee> getTraineeStorage() {
        return new HashMap<>(traineeStorage);
    }

    public Trainee getTrainee(Long id) {
        return traineeStorage.get(id);
    }

    public void saveTrainee(Trainee trainee) {
        if (trainee.getId() == null) {
            trainee.setId(traineeIdGenerator.getAndIncrement());
        }
        traineeStorage.put(trainee.getId(), trainee);
        logger.debug("Saved trainee with ID: {}", trainee.getId());
    }

    public void deleteTrainee(Long id) {
        traineeStorage.remove(id);
        logger.debug("Deleted trainee with ID: {}", id);
    }

    // ==================== Trainer Storage Methods ====================

    public Map<Long, Trainer> getTrainerStorage() {
        return new HashMap<>(trainerStorage);
    }

    public Trainer getTrainer(Long id) {
        return trainerStorage.get(id);
    }

    public void saveTrainer(Trainer trainer) {
        if (trainer.getId() == null) {
            trainer.setId(trainerIdGenerator.getAndIncrement());
        }
        trainerStorage.put(trainer.getId(), trainer);
        logger.debug("Saved trainer with ID: {}", trainer.getId());
    }

    public void deleteTrainer(Long id) {
        trainerStorage.remove(id);
        logger.debug("Deleted trainer with ID: {}", id);
    }

    // ==================== Training Storage Methods ====================

    public Map<Long, Training> getTrainingStorage() {
        return new HashMap<>(trainingStorage);
    }

    public Training getTraining(Long id) {
        return trainingStorage.get(id);
    }

    public void saveTraining(Training training) {
        if (training.getId() == null) {
            training.setId(trainingIdGenerator.getAndIncrement());
        }
        trainingStorage.put(training.getId(), training);
        logger.debug("Saved training with ID: {}", training.getId());
    }

    // ==================== TrainingType Storage Methods ====================

    public Map<Long, TrainingType> getTrainingTypeStorage() {
        return new HashMap<>(trainingTypeStorage);
    }

    public TrainingType getTrainingType(Long id) {
        return trainingTypeStorage.get(id);
    }

    public void saveTrainingType(TrainingType trainingType) {
        if (trainingType.getId() == null) {
            trainingType.setId(trainingTypeIdGenerator.getAndIncrement());
        }
        trainingTypeStorage.put(trainingType.getId(), trainingType);
        logger.debug("Saved training type with ID: {}", trainingType.getId());
    }

    // ==================== Utility Methods ====================

    public void clearAll() {
        traineeStorage.clear();
        trainerStorage.clear();
        trainingStorage.clear();
        trainingTypeStorage.clear();
        logger.info("All storage cleared");
    }
}