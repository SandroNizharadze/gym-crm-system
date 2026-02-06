package config;

import dao.TrainingTypeDao;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Initializes the database with constant training type values.
 * Training types are predefined and cannot be modified from the application.
 * Uses CommandLineRunner to ensure execution after all beans are initialized.
 *
 * Uses TransactionTemplate instead of @Transactional because
 * CommandLineRunner.run() is called directly by Spring Boot (not through a
 * proxy),
 * so declarative @Transactional would not be effective.
 */
@Component
@Order(1)
@org.springframework.context.annotation.Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final TrainingTypeDao trainingTypeDao;
    private final TransactionTemplate txTemplate;

    // Predefined training types (constants)
    private static final List<String> TRAINING_TYPES = Arrays.asList(
            "Fitness", "Yoga", "Zumba", "Stretching", "Resistance",
            "Cardio", "Weightlifting", "CrossFit", "Pilates", "Boxing");

    public DataInitializer(TrainingTypeDao trainingTypeDao,
            PlatformTransactionManager transactionManager) {
        this.trainingTypeDao = trainingTypeDao;
        this.txTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(String... args) {
        logger.info("Starting data initialization...");
        txTemplate.executeWithoutResult(status -> initializeTrainingTypes());
        logger.info("Data initialization completed.");
    }

    /**
     * Populates the training_type table with predefined values.
     * Only inserts training types that don't already exist.
     */
    private void initializeTrainingTypes() {
        try {
            List<TrainingType> existingTypes = trainingTypeDao.findAll();

            if (existingTypes.isEmpty()) {
                logger.info("Initializing training types...");
                for (String typeName : TRAINING_TYPES) {
                    TrainingType trainingType = new TrainingType(typeName);
                    trainingTypeDao.create(trainingType);
                    logger.debug("Created training type: {}", typeName);
                }
                logger.info("Successfully initialized {} training types.", TRAINING_TYPES.size());
            } else {
                logger.info("Training types already initialized. Found {} existing types.",
                        existingTypes.size());
            }

        } catch (Exception e) {
            logger.error("Error initializing training types", e);
            throw new RuntimeException("Failed to initialize training types", e);
        }
    }
}
