import config.AppConfig;
import facade.GymFacade;
import model.Trainee;
import model.Trainer;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.List;

/**
 * Main application class to demonstrate Gym CRM functionality
 */
public class GymCrmApplication {

    private static final Logger log = LoggerFactory.getLogger(GymCrmApplication.class);

    public static void main(String[] args) {
        log.info("Starting Gym CRM Application...");

        // Initialize Spring Application Context
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        // Get Facade
        GymFacade gymFacade = context.getBean(GymFacade.class);

        log.info("Application context initialized successfully");

        // Demonstrate functionality
        demonstrateApplication(gymFacade);

        log.info("Gym CRM Application finished");
    }

    private static void demonstrateApplication(GymFacade facade) {
        log.info("========== Starting Demonstration ==========");

        // 1. Display pre-loaded data
        displayPreloadedData(facade);

        // 2. Create new Trainee
        createNewTrainee(facade);

        // 3. Create new Trainer
        createNewTrainer(facade);

        // 4. Update Trainee
        updateTrainee(facade);

        // 5. Create Training
        createTraining(facade);

        // 6. Delete Trainee
        deleteTrainee(facade);

        log.info("========== Demonstration Complete ==========");
    }

    private static void displayPreloadedData(GymFacade facade) {
        log.info("\n--- Displaying Pre-loaded Data ---");

        List<Trainee> trainees = facade.getAllTrainees();
        log.info("Total Trainees: {}", trainees.size());
        trainees.forEach(t -> log.info("  - {} (ID: {})",
                t.getUsername(), t.getId()));

        List<Trainer> trainers = facade.getAllTrainers();
        log.info("Total Trainers: {}", trainers.size());
        trainers.forEach(t -> log.info("  - {} - {} (ID: {})",
                t.getUsername(),
                t.getSpecialization() != null ? t.getSpecialization().getTrainingTypeName() : "N/A",
                t.getId()));

        List<Training> trainings = facade.getAllTrainings();
        log.info("Total Trainings: {}", trainings.size());
        trainings.forEach(t -> log.info("  - {} ({}) on {} (ID: {})",
                t.getTrainingName(),
                t.getTrainingType() != null ? t.getTrainingType().getTrainingTypeName() : "N/A",
                t.getTrainingDate(), t.getId()));
    }

    private static void createNewTrainee(GymFacade facade) {
        log.info("\n--- Creating New Trainee ---");

        Trainee trainee = facade.createTrainee(
                "Alice",
                "Johnson",
                LocalDate.of(1993, 7, 15),
                "456 Elm Street",
                true);

        log.info("Created Trainee:");
        log.info("  ID: {}", trainee.getId());
        log.info("  Username: {}", trainee.getUsername());
        log.info("  Password: {}", trainee.getPassword());
        log.info("  Date of Birth: {}", trainee.getDateOfBirth());
        log.info("  Address: {}", trainee.getAddress());
    }

    private static void createNewTrainer(GymFacade facade) {
        log.info("\n--- Creating New Trainer ---");

        Trainer trainer = facade.createTrainer(
                "Bob",
                "Smith",
                "CrossFit",
                true);

        log.info("Created Trainer:");
        log.info("  ID: {}", trainer.getId());
        log.info("  Username: {}", trainer.getUsername());
        log.info("  Password: {}", trainer.getPassword());
        log.info("  Specialization: {}",
                trainer.getSpecialization() != null ? trainer.getSpecialization().getTrainingTypeName() : "N/A");
    }

    private static void updateTrainee(GymFacade facade) {
        log.info("\n--- Updating Trainee ---");

        // Update the first trainee
        List<Trainee> trainees = facade.getAllTrainees();
        if (!trainees.isEmpty()) {
            Trainee trainee = trainees.get(0);
            Long id = trainee.getId();

            Trainee updated = facade.updateTrainee(
                    id,
                    trainee.getFirstName(),
                    trainee.getLastName(),
                    trainee.getDateOfBirth(),
                    "999 Updated Avenue",
                    true);

            log.info("Updated Trainee ID {}: New Address = {}", id, updated.getAddress());
        }
    }

    private static void createTraining(GymFacade facade) {
        log.info("\n--- Creating Training Session ---");

        List<Trainee> trainees = facade.getAllTrainees();
        List<Trainer> trainers = facade.getAllTrainers();

        if (!trainees.isEmpty() && !trainers.isEmpty()) {
            Training training = facade.createTraining(
                    trainees.get(0).getId(),
                    trainers.get(0).getId(),
                    "Morning Session",
                    "General Fitness",
                    LocalDate.now(),
                    60);

            log.info("Created Training:");
            log.info("  ID: {}", training.getId());
            log.info("  Name: {}", training.getTrainingName());
            log.info("  Type: {}",
                    training.getTrainingType() != null ? training.getTrainingType().getTrainingTypeName() : "N/A");
            log.info("  Date: {}", training.getTrainingDate());
            log.info("  Duration: {} minutes", training.getTrainingDuration());
        }
    }

    private static void deleteTrainee(GymFacade facade) {
        log.info("\n--- Deleting Trainee ---");

        List<Trainee> trainees = facade.getAllTrainees();
        if (trainees.size() > 1) {
            Long idToDelete = trainees.get(trainees.size() - 1).getId();
            boolean deleted = facade.deleteTrainee(idToDelete);

            if (deleted) {
                log.info("Successfully deleted trainee with ID: {}", idToDelete);
                log.info("Remaining trainees: {}", facade.getAllTrainees().size());
            } else {
                log.warn("Failed to delete trainee with ID: {}", idToDelete);
            }
        }
    }
}