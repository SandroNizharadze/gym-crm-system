package service;

import dao.TrainerDao;
import model.Trainer;
import model.TrainingType;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for managing Trainer operations
 */
@Service
public class TrainerService {

    private static final Logger logger = LoggerFactory.getLogger(TrainerService.class);

    private TrainerDao trainerDao;
    private UserService userService;
    private TrainingTypeService trainingTypeService;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    /**
     * Create a new trainer profile
     * 
     * @param firstName          first name
     * @param lastName           last name
     * @param specializationName specialization name
     * @param isActive           active status
     * @return the created Trainer with credentials
     */
    public Trainer createTrainer(String firstName, String lastName, String specializationName, Boolean isActive) {
        logger.info("Creating trainer profile for: {} {}", firstName, lastName);

        // Validate inputs
        validateTrainerInputs(firstName, lastName, specializationName);

        // Get or create training type
        TrainingType specialization = trainingTypeService.getTrainingTypeByName(specializationName)
                .orElseGet(() -> {
                    logger.warn("Training type '{}' not found, creating new one", specializationName);
                    return trainingTypeService.createTrainingType(specializationName);
                });

        // Create User with globally unique username via UserService
        User user = userService.createUser(firstName, lastName, isActive);

        // Create Trainer object
        Trainer trainer = new Trainer();
        trainer.setFirstName(user.getFirstName());
        trainer.setLastName(user.getLastName());
        trainer.setUsername(user.getUsername());
        trainer.setPassword(user.getPassword());
        trainer.setActive(user.isActive());
        trainer.setSpecialization(specialization);

        // Save to DAO
        Trainer savedTrainer = trainerDao.create(trainer);

        logger.debug("Trainer created with username: {}", savedTrainer.getUsername());

        return savedTrainer;
    }

    /**
     * Update an existing trainer profile
     * 
     * @param id                 trainer ID
     * @param firstName          first name
     * @param lastName           last name
     * @param specializationName specialization name
     * @param isActive           active status
     * @return updated Trainer
     */
    public Trainer updateTrainer(Long id, String firstName, String lastName,
            String specializationName, Boolean isActive) {
        logger.info("Updating trainer with ID: {}", id);

        // Validate inputs
        validateTrainerInputs(firstName, lastName, specializationName);

        // Find existing trainer
        Optional<Trainer> existingTrainerOpt = trainerDao.findById(id);
        if (existingTrainerOpt.isEmpty()) {
            logger.error("Trainer with ID: {} not found for update", id);
            throw new IllegalArgumentException("Trainer not found with ID: " + id);
        }

        Trainer trainer = existingTrainerOpt.get();

        // Get or create training type
        TrainingType specialization = trainingTypeService.getTrainingTypeByName(specializationName)
                .orElseGet(() -> {
                    logger.warn("Training type '{}' not found, creating new one", specializationName);
                    return trainingTypeService.createTrainingType(specializationName);
                });

        // Update fields
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setActive(isActive);
        trainer.setSpecialization(specialization);

        // Save updated trainer
        Trainer updatedTrainer = trainerDao.update(trainer);

        logger.info("Trainer with ID: {} updated successfully", id);
        return updatedTrainer;
    }

    /**
     * Update trainer profile by username
     * 
     * @param username           trainer's username
     * @param firstName          first name
     * @param lastName           last name
     * @param specializationName specialization name
     * @param isActive           active status
     * @return updated Trainer
     */
    public Trainer updateTrainerByUsername(String username, String firstName, String lastName,
            String specializationName, Boolean isActive) {
        logger.info("Updating trainer with username: {}", username);

        // Validate inputs
        validateTrainerInputs(firstName, lastName, specializationName);

        // Find existing trainer
        Optional<Trainer> existingTrainerOpt = trainerDao.findByUsername(username);
        if (existingTrainerOpt.isEmpty()) {
            logger.error("Trainer with username: {} not found for update", username);
            throw new IllegalArgumentException("Trainer not found with username: " + username);
        }

        Trainer trainer = existingTrainerOpt.get();

        // Get or create training type
        TrainingType specialization = trainingTypeService.getTrainingTypeByName(specializationName)
                .orElseGet(() -> {
                    logger.warn("Training type '{}' not found, creating new one", specializationName);
                    return trainingTypeService.createTrainingType(specializationName);
                });

        // Update fields
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setActive(isActive);
        trainer.setSpecialization(specialization);

        // Save updated trainer
        Trainer updatedTrainer = trainerDao.update(trainer);

        logger.info("Trainer with username: {} updated successfully", username);
        return updatedTrainer;
    }

    /**
     * Delete a trainer profile by ID
     * 
     * @param id trainer ID
     * @return true if deleted, false if not found
     */
    public boolean deleteTrainer(Long id) {
        logger.info("Deleting trainer profile with ID: {}", id);

        boolean deleted = trainerDao.delete(id);

        if (deleted) {
            logger.info("Trainer profile deleted successfully: {}", id);
        } else {
            logger.warn("Trainer profile not found for deletion: {}", id);
        }

        return deleted;
    }

    /**
     * Activate trainer profile
     * 
     * @param username trainer's username
     * @return updated Trainer
     */
    public Trainer activateTrainer(String username) {
        logger.info("Activating trainer: {}", username);

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            logger.error("Trainer with username: {} not found", username);
            throw new IllegalArgumentException("Trainer not found: " + username);
        }

        Trainer trainer = trainerOpt.get();
        trainer.setActive(true);

        Trainer updated = trainerDao.update(trainer);
        logger.info("Trainer {} activated successfully", username);
        return updated;
    }

    /**
     * Deactivate trainer profile
     * 
     * @param username trainer's username
     * @return updated Trainer
     */
    public Trainer deactivateTrainer(String username) {
        logger.info("Deactivating trainer: {}", username);

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            logger.error("Trainer with username: {} not found", username);
            throw new IllegalArgumentException("Trainer not found: " + username);
        }

        Trainer trainer = trainerOpt.get();
        trainer.setActive(false);

        Trainer updated = trainerDao.update(trainer);
        logger.info("Trainer {} deactivated successfully", username);
        return updated;
    }

    /**
     * Change trainer password
     * 
     * @param username    trainer's username
     * @param oldPassword old password
     * @param newPassword new password
     * @return true if password changed successfully
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        logger.info("Changing password for trainer: {}", username);

        // Authenticate
        if (!authenticateTrainer(username, oldPassword)) {
            logger.error("Authentication failed for trainer: {}", username);
            throw new IllegalArgumentException("Invalid credentials");
        }

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            logger.error("Trainer with username: {} not found", username);
            return false;
        }

        Trainer trainer = trainerOpt.get();
        trainer.setPassword(newPassword);
        trainerDao.update(trainer);

        logger.info("Password changed successfully for trainer: {}", username);
        return true;
    }

    /**
     * Authenticate trainer (username and password matching)
     * 
     * @param username trainer's username
     * @param password trainer's password
     * @return true if authenticated, false otherwise
     */
    public boolean authenticateTrainer(String username, String password) {
        logger.debug("Authenticating trainer: {}", username);

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            logger.warn("Trainer not found for authentication: {}", username);
            return false;
        }

        Trainer trainer = trainerOpt.get();
        boolean authenticated = password != null && password.equals(trainer.getPassword());

        if (authenticated) {
            logger.debug("Trainer authenticated successfully: {}", username);
        } else {
            logger.warn("Authentication failed for trainer: {}", username);
        }

        return authenticated;
    }

    /**
     * Get trainer by ID
     * 
     * @param id trainer ID
     * @return Optional containing Trainer if found
     */
    public Optional<Trainer> getTrainerById(Long id) {
        logger.debug("Retrieving trainer with ID: {}", id);
        return trainerDao.findById(id);
    }

    /**
     * Get trainer by username
     * 
     * @param username trainer's username
     * @return Optional containing Trainer if found
     */
    public Optional<Trainer> getTrainerByUsername(String username) {
        logger.debug("Retrieving trainer with username: {}", username);
        return trainerDao.findByUsername(username);
    }

    /**
     * Get all trainers
     * 
     * @return list of all trainers
     */
    public java.util.List<Trainer> getAllTrainers() {
        logger.debug("Retrieving all trainers");
        return trainerDao.findAll();
    }

    /**
     * Authenticate trainer by username and password
     *
     * @param username trainer username
     * @param password trainer password
     * @return true if authentication successful, false otherwise
     */
    public boolean authenticateTrainer(String username, String password) {
        logger.debug("Authenticating trainer: {}", username);

        Optional<Trainer> trainer = trainerDao.findByUsername(username);
        if (trainer.isPresent() && trainer.get().getPassword().equals(password)) {
            logger.info("Trainer authenticated successfully: {}", username);
            return true;
        }

        logger.warn("Trainer authentication failed for: {}", username);
        return false;
    }

    /**
     * Change trainer password
     *
     * @param username    trainer username
     * @param oldPassword current password
     * @param newPassword new password
     * @return true if password changed successfully, false otherwise
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        logger.info("Attempting to change password for trainer: {}", username);

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            logger.debug("Trainer not found: {}", username);
            return false;
        }

        Trainer trainer = trainerOpt.get();
        if (!trainer.getPassword().equals(oldPassword)) {
            logger.warn("Old password does not match for trainer: {}", username);
            return false;
        }

        trainer.setPassword(newPassword);
        trainerDao.update(trainer);
        logger.info("Password changed successfully for trainer: {}", username);
        return true;
    }

    /**
     * Activate or deactivate trainer profile
     *
     * @param username trainer username
     * @param isActive new active status
     */
    public void setActiveStatus(String username, Boolean isActive) {
        logger.info("Setting active status for trainer: {} to {}", username, isActive);

        Optional<Trainer> trainerOpt = trainerDao.findByUsername(username);
        if (trainerOpt.isEmpty()) {
            throw new IllegalArgumentException("Trainer not found: " + username);
        }

        Trainer trainer = trainerOpt.get();
        trainer.setActive(isActive);
        trainerDao.update(trainer);
        logger.info("Active status updated for trainer: {}", username);
    }

    /**
     * Get active trainers not assigned to the given trainee
     *
     * @param traineeUsername trainee's username
     * @return list of trainers not assigned to the trainee
     */
    public List<Trainer> getNotAssignedTrainers(String traineeUsername) {
        logger.info("Getting trainers not assigned to trainee: {}", traineeUsername);

        // For now, return all active trainers (simplified implementation)
        // In a real scenario, this would query the many-to-many relationship
        return trainerDao.findAll().stream()
                .filter(Trainer::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Get trainers assigned to a trainee
     *
     * @param traineeUsername trainee's username
     * @return list of assigned trainers
     */
    public List<Trainer> getTrainersForTrainee(String traineeUsername) {
        logger.info("Getting trainers for trainee: {}", traineeUsername);

        // Simplified implementation - returns empty list
        // In a real scenario, this would query the many-to-many relationship
        return Collections.emptyList();
    }

    /**
     * Validate trainer inputs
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

}
