package storage;

import model.User;
import model.Trainee;
import model.Trainer;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import util.*;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static util.UsernameGenerator.generateUsername;

/**
 * In-memory storage for all entities using separate namespaces
 */
@Component
public class Storage {
    private static final Logger logger = LoggerFactory.getLogger(Storage.class);

    // Separate storage maps for each entity type
    private final Map<Long, Trainee> traineeStorage = new ConcurrentHashMap<>();
    private final Map<Long, Trainer> trainerStorage = new ConcurrentHashMap<>();
    private final Map<Long, Training> trainingStorage = new ConcurrentHashMap<>();

    // ID generators for each entity
    private final AtomicLong traineeIdGenerator = new AtomicLong(1);
    private final AtomicLong trainerIdGenerator = new AtomicLong(1);
    private final AtomicLong trainingIdGenerator = new AtomicLong(1);

    @Value("${storage.data.file}")
    private Resource dataFile;

    @Autowired
    private UsernameGenerator usernameGenerator;
    @Autowired
    private PasswordGenerator passwordGenerator;

    /**
     * Initialize storage with data from file after bean construction
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing storage from data file...");
        if (dataFile != null && dataFile.exists()) {
            try {
                loadDataFromFile();
                logger.info("Storage initialized successfully. Trainees: {}, Trainers: {}, Trainings: {}",
                        traineeStorage.size(), trainerStorage.size(), trainingStorage.size());
            } catch (IOException e) {
                logger.error("Failed to load data from file: {}", e.getMessage(), e);
            }
        } else {
            logger.warn("Data file not found or not configured. Starting with empty storage.");
        }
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

        // Generate username and password for loaded data
        Set<String> existingUsernames = getAllExistingUsernames();
        String username = generateUsername(firstName, lastName, existingUsernames);
        String password = passwordGenerator.generatePassword();


        User user = new User(firstName, lastName, null, null, true);
        Trainee trainee = new Trainee(traineeIdGenerator.getAndIncrement(), dateOfBirth, address, user);
        traineeStorage.put(trainee.getId(), trainee);

        logger.debug("Loaded trainee: {} {}", firstName, lastName);
    }

    private void createTrainerFromData(String[] parts) {
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        String specialization = parts[3].trim();

        User user = new User(firstName, lastName, null, null, true);
        Trainer trainer = new Trainer(trainerIdGenerator.getAndIncrement(), specialization, user);
        trainerStorage.put(trainer.getId(), trainer);

        logger.debug("Loaded trainer: {} {}", firstName, lastName);
    }

    private void createTrainingFromData(String[] parts) {
        Long traineeId = Long.parseLong(parts[1].trim());
        Long trainerId = Long.parseLong(parts[2].trim());
        String trainingName = parts[3].trim();
        String trainingType = parts[4].trim();
        LocalDate trainingDate = LocalDate.parse(parts[5].trim());
        Integer duration = Integer.parseInt(parts[6].trim());

        Training training = new Training(
                trainingIdGenerator.getAndIncrement(),
                traineeId,
                trainerId,
                trainingName,
                trainingType,
                trainingDate,
                duration
        );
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

    public Long getNextTraineeId() {
        return traineeIdGenerator.get();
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

    public Long getNextTrainerId() {
        return trainerIdGenerator.get();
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

    public Long getNextTrainingId() {
        return trainingIdGenerator.get();
    }

    // ==================== Utility Methods ====================

    private Set<String> getAllExistingUsernames() {
        Set<String> usernames = ConcurrentHashMap.newKeySet();

        for (Trainee trainee : traineeStorage.values()) {
            usernames.add(trainee.getUser().getUsername());
        }
        for (Trainer trainer : trainerStorage.values()) {
            usernames.add(trainer.getUser().getUsername());
        }

        return usernames;
    }

    public void clearAll() {
        traineeStorage.clear();
        trainerStorage.clear();
        trainingStorage.clear();
        logger.info("All storage cleared");
    }
}