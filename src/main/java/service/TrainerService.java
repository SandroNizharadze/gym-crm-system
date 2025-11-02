package service;

import dao.TrainerDao;
import model.Trainer;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import util.PasswordGenerator;
import util.UsernameGenerator;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.Set;

/**
 * Service class for managing Trainer operations
 */
@Service
public class TrainerService {

    private static final Logger logger = LoggerFactory.getLogger(TrainerService.class);

    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }


    /**
     * Create a new trainer profile
     * @param firstName first name
     * @param lastName last name
     * @param specialization specialization
     * @param isActive active status
     * @return the created Trainer with credentials
     */
    public Trainer createTrainer(String firstName, String lastName, String specialization, Boolean isActive) {
        logger.info("Creating trainer profile for: {} {}", firstName, lastName);

        // Validate inputs
        validateTrainerInputs(firstName, lastName, specialization);

        // Get existing usernames to ensure uniqueness
        Set<String> existingUsernames = getAllExistingUsernames();

        // Generate username and password
        String username = usernameGenerator.generateUsername(firstName, lastName, existingUsernames);
        String password = passwordGenerator.generatePassword();

        // Create Trainer object
        Trainer trainer = new Trainer();
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPassword(password);
        trainer.setUser(user);

        // Save to DAO
        trainerDao.create(trainer);

        logger.debug("Trainer created with username: {}", username);

        return trainer;
    }

    /**
     * Update an existing trainer profile
     * @param id trainer ID
     * @param firstName first name
     * @param lastName last name
     * @param specialization specialization
     * @param isActive active status
     * @return updated Trainer
     */
    public Trainer updateTrainer(Long id, String firstName, String lastName,
                                 String specialization, Boolean isActive) {
        logger.info("Updating trainer with ID: {}", id);

        // Validate inputs
        validateTrainerInputs(firstName, lastName, specialization);

        // Find existing trainer
        Optional<Trainer> existingTrainerOpt = trainerDao.findById(id);
        if (existingTrainerOpt.isEmpty()) {
            logger.error("Trainer with ID: {} not found for update", id);
            throw new IllegalArgumentException("Trainer not found with ID: " + id);
        }

        Trainer trainer = existingTrainerOpt.get();

        // Update fields
        trainer.getUser().setFirstName(firstName);
        trainer.getUser().setLastName(lastName);
        trainer.setSpecialization(specialization);

        // Save updated trainer
        Trainer updatedTrainer = trainerDao.update(trainer);

        logger.info("Trainer with ID: {} updated successfully", id);
        return updatedTrainer;
    }

    /**
     * Get trainer by ID
     * @param id trainer ID
     * @return Optional containing Trainer if found
     */
    public Optional<Trainer> getTrainerById(Long id) {
        logger.debug("Retrieving trainer with ID: {}", id);
        return trainerDao.findById(id);
    }

    /**
     * Get trainer by username
     * @param username trainer's username
     * @return Optional containing Trainer if found
     */
    public Optional<Trainer> getTrainerByUsername(String username) {
        logger.debug("Retrieving trainer with username: {}", username);
        return trainerDao.findByUsername(username);
    }


    /**
     * Get all trainers
     * @return list of all trainers
     */
    public java.util.List<Trainer> getAllTrainers() {
        logger.debug("Retrieving all trainers");
        return trainerDao.findAll();
    }

    /**
     * Get all trainers
     */
    private void validateTrainerInputs(String firstName, String lastName, String specialization) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be null or empty");
        }
    }

    /**
     * Retrieve all existing usernames to ensure uniqueness
     * @return set of existing usernames
     */
    private Set<String> getAllExistingUsernames() {
        return trainerDao.findAll().stream()
                .map(trainer -> trainer.getUser().getUsername())
                .collect(java.util.stream.Collectors.toSet());
    }

}
