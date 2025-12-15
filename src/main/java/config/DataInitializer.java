package config;

import model.TrainingType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

/**
 * Initializes the database with constant training type values.
 * Training types are predefined and cannot be modified from the application.
 */
@Component
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final SessionFactory sessionFactory;

    // Predefined training types (constants)
    private static final List<String> TRAINING_TYPES = Arrays.asList(
            "Fitness",
            "Yoga",
            "Zumba",
            "Stretching",
            "Resistance",
            "Cardio",
            "Weightlifting",
            "CrossFit",
            "Pilates",
            "Boxing"
    );

    @Autowired
    public DataInitializer(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Initializes training types in the database.
     * Called automatically after bean construction.
     */
    @PostConstruct
    public void initializeData() {
        logger.info("Starting data initialization...");
        initializeTrainingTypes();
        logger.info("Data initialization completed.");
    }

    /**
     * Populates the training_type table with predefined values.
     * Only inserts training types that don't already exist.
     */
    private void initializeTrainingTypes() {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            // Check if training types already exist
            Long count = session.createQuery("SELECT COUNT(t) FROM TrainingType t", Long.class)
                    .getSingleResult();

            if (count == 0) {
                logger.info("Initializing training types...");
                for (String typeName : TRAINING_TYPES) {
                    TrainingType trainingType = new TrainingType(typeName);
                    session.persist(trainingType);
                    logger.debug("Created training type: {}", typeName);
                }
                transaction.commit();
                logger.info("Successfully initialized {} training types.", TRAINING_TYPES.size());
            } else {
                logger.info("Training types already initialized. Found {} existing types.", count);
                transaction.commit();
            }

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error initializing training types", e);
            throw new RuntimeException("Failed to initialize training types", e);
        }
    }
}

