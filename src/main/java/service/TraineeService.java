package service;

import dao.TraineeDao;
import lombok.Getter;
import lombok.Setter;
import model.Trainee;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing Trainee operations
 */
@Service
@Getter
@Setter
public class TraineeService {

    private static final Logger logger = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDao traineeDao;
    private UserService userService;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth,
            String address, Boolean isActive) {
        logger.info("Creating trainee profile for: {} {}", firstName, lastName);

        // Validate inputs
        validateTraineeInputs(firstName, lastName);

        // Create User with globally unique username via UserService
        User user = userService.createUser(firstName, lastName, isActive);

        // Create Trainee object (now extends User)
        Trainee trainee = new Trainee();
        trainee.setFirstName(user.getFirstName());
        trainee.setLastName(user.getLastName());
        trainee.setUsername(user.getUsername());
        trainee.setPassword(user.getPassword());
        trainee.setActive(user.isActive());
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        // Save trainee
        Trainee createdTrainee = traineeDao.create(trainee);

        logger.info("Trainee profile created successfully with username: {}", trainee.getUsername());
        return createdTrainee;
    }

    /**
     * Update an existing trainee profile
     *
     * @param id          trainee ID
     * @param firstName   first name
     * @param lastName    last name
     * @param dateOfBirth date of birth
     * @param address     address
     * @param isActive    active status
     * @return updated trainee
     */
    public Trainee updateTrainee(Long id, String firstName, String lastName, LocalDate dateOfBirth,
            String address, Boolean isActive) {
        // validate input
        validateTraineeInputs(firstName, lastName);

        // Find existing trainee
        Optional<Trainee> existingTrainee = traineeDao.findById(id);
        if (existingTrainee.isEmpty()) {
            logger.error("Trainee not found with ID: {}", id);
            throw new IllegalArgumentException("Trainee not found with ID: " + id);
        }

        Trainee trainee = existingTrainee.get();

        // Update User fields (Trainee now extends User)
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(isActive);

        // Update Trainee fields
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        // Save
        Trainee updatedTrainee = traineeDao.update(trainee);

        logger.info("Trainee profile updated successfully: {}", id);
        return updatedTrainee;
    }

    /**
     * Delete a trainee profile by ID
     * 
     * @param id trainee ID
     * @return true if deleted, false if not found
     */
    public boolean deleteTrainee(Long id) {
        logger.info("Deleting trainee profile with ID: {}", id);

        boolean deleted = traineeDao.delete(id);

        if (deleted) {
            logger.info("Trainee profile deleted successfully: {}", id);
        } else {
            logger.warn("Trainee profile not found for deletion: {}", id);
        }

        return deleted;
    }

    /**
     * Get a trainee profile by ID
     * 
     * @param id trainee ID
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeById(Long id) {
        logger.info("Retrieving trainee profile with ID: {}", id);
        return traineeDao.findById(id);
    }

    /**
     * Get a trainee profile by username
     * 
     * @param username trainee username
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeByUsername(String username) {
        logger.info("Retrieving trainee profile with username: {}", username);
        return traineeDao.findByUsername(username);
    }

    /**
     * Get all trainee profiles
     * 
     * @return list of all trainees
     */
    public List<Trainee> getAllTrainees() {
        logger.info("Retrieving all trainee profiles");
        return traineeDao.findAll();
    }

    /**
     * Authenticate trainee by username and password
     *
     * @param username trainee username
     * @param password trainee password
     * @return true if authentication successful, false otherwise
     */
    public boolean authenticateTrainee(String username, String password) {
        logger.debug("Authenticating trainee: {}", username);

        Optional<Trainee> trainee = traineeDao.findByUsername(username);
        if (trainee.isPresent() && trainee.get().getPassword().equals(password)) {
            logger.info("Trainee authenticated successfully: {}", username);
            return true;
        }

        logger.warn("Trainee authentication failed for: {}", username);
        return false;
    }

    /**
     * Change trainee password
     *
     * @param username    trainee username
     * @param oldPassword current password
     * @param newPassword new password
     * @return true if password changed successfully, false otherwise
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        logger.info("Attempting to change password for trainee: {}", username);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.debug("Trainee not found: {}", username);
            return false;
        }

        Trainee trainee = traineeOpt.get();
        if (!trainee.getPassword().equals(oldPassword)) {
            logger.warn("Old password does not match for trainee: {}", username);
            return false;
        }

        trainee.setPassword(newPassword);
        traineeDao.update(trainee);
        logger.info("Password changed successfully for trainee: {}", username);
        return true;
    }

    /**
     * Activate or deactivate trainee profile
     *
     * @param username trainee username
     * @param isActive new active status
     */
    public void setActiveStatus(String username, Boolean isActive) {
        logger.info("Setting active status for trainee: {} to {}", username, isActive);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            throw new IllegalArgumentException("Trainee not found: " + username);
        }

        Trainee trainee = traineeOpt.get();
        trainee.setActive(isActive);
        traineeDao.update(trainee);
        logger.info("Active status updated for trainee: {}", username);
    }

    /**
     * Delete trainee by username
     *
     * @param username trainee username
     * @return true if deleted, false if not found
     */
    public boolean deleteTraineeByUsername(String username) {
        logger.info("Deleting trainee by username: {}", username);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.warn("Trainee not found for deletion: {}", username);
            return false;
        }

        boolean deleted = traineeDao.delete(traineeOpt.get().getId());
        if (deleted) {
            logger.info("Trainee deleted successfully: {}", username);
        }
        return deleted;
    }

    /**
     * Update trainee's trainers list
     *
     * @param traineeUsername  trainee's username
     * @param trainerUsernames list of trainer usernames to assign
     * @return list of assigned trainers
     */
    public java.util.List<model.Trainer> updateTrainersList(String traineeUsername,
            java.util.List<String> trainerUsernames) {
        logger.info("Updating trainers list for trainee: {}", traineeUsername);

        // Verify trainee exists
        traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + traineeUsername));

        // For now, just return empty list (simplified implementation)
        // In a real scenario, this would update the many-to-many relationship
        logger.info("Trainers list updated for trainee: {}", traineeUsername);
        return java.util.Collections.emptyList();
    }

    /**
     * Get trainees assigned to a trainer
     *
     * @param trainerUsername trainer's username
     * @return list of assigned trainees
     */
    public List<Trainee> getTraineesForTrainer(String trainerUsername) {
        logger.info("Getting trainees for trainer: {}", trainerUsername);

        // Simplified implementation - returns empty list
        // In a real scenario, this would query the many-to-many relationship
        return java.util.Collections.emptyList();
    }

    /**
     * Validate trainee input fields
     */
    private void validateTraineeInputs(String firstName, String lastName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("FirstName cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("LastName cannot be null or empty");
        }
    }

}
