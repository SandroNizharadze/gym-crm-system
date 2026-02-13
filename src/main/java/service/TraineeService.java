package service;

import dao.TraineeDao;
import model.Trainee;
import model.Trainer;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing Trainee operations
 */
@Service
public class TraineeService {

    private static final Logger logger = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDao traineeDao;
    private UserService userService;
    private TrainingService trainingService;
    private WorkloadClient workloadClient;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    public void setTrainingService(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @Autowired
    public void setWorkloadClient(WorkloadClient workloadClient) {
        this.workloadClient = workloadClient;
    }

    /**
     * Lightweight liveness check used by health indicators.
     *
     * @return true if the trainee service can access the database
     */
    public boolean isAlive() {
        try {
            return traineeDao.existsAny();
        } catch (Exception e) {
            logger.error("TraineeService liveness check failed", e);
            return false;
        }
    }

    /**
     * Create a new trainee profile
     *
     * @param firstName   first name
     * @param lastName    last name
     * @param dateOfBirth date of birth (optional)
     * @param address     address (optional)
     * @param isActive    active status
     * @return created Trainee with credentials
     */
    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth,
            String address, Boolean isActive) {
        logger.info("Creating trainee profile for: {} {}", firstName, lastName);

        // Validate inputs
        validateTraineeInputs(firstName, lastName);

        // Create User with globally unique username via UserService
        User user = userService.createUser(firstName, lastName, isActive);

        // Keep the raw password to return to the caller
        String rawPassword = user.getPassword();

        // Create Trainee object
        Trainee trainee = new Trainee();
        trainee.setFirstName(user.getFirstName());
        trainee.setLastName(user.getLastName());
        trainee.setUsername(user.getUsername());
        // Store encoded password in DB
        String encodedPassword = passwordEncoder.encode(rawPassword);
        trainee.setPassword(encodedPassword);
        trainee.setActive(user.isActive());
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        // Save trainee
        Trainee createdTrainee = traineeDao.create(trainee);

        logger.info("Trainee profile created successfully with username: {}", trainee.getUsername());

        // Set the raw password on the returned object so the controller can send it to
        // the user.
        // The DB already has the hashed version; this is only for the registration
        // response.
        createdTrainee.setPassword(rawPassword);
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

        // Update User fields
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
     * Update trainee profile by username
     *
     * @param username    trainee's username
     * @param firstName   first name
     * @param lastName    last name
     * @param dateOfBirth date of birth
     * @param address     address
     * @param isActive    active status
     * @return updated Trainee
     */
    public Trainee updateTraineeByUsername(String username, String firstName, String lastName,
            LocalDate dateOfBirth, String address, Boolean isActive) {
        logger.info("Updating trainee with username: {}", username);

        // Validate inputs
        validateTraineeInputs(firstName, lastName);

        // Find existing trainee
        Optional<Trainee> existingTrainee = traineeDao.findByUsername(username);
        if (existingTrainee.isEmpty()) {
            logger.error("Trainee not found with username: {}", username);
            throw new IllegalArgumentException("Trainee not found with username: " + username);
        }

        Trainee trainee = existingTrainee.get();

        // Update fields
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(isActive);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        // Save
        Trainee updatedTrainee = traineeDao.update(trainee);

        logger.info("Trainee profile updated successfully: {}", username);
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
     * Delete trainee profile by username (hard delete with cascade)
     * Notifies workload service about deleted trainings.
     *
     * @param username trainee's username
     * @return true if deleted, false if not found
     */
    @Transactional
    public boolean deleteTraineeByUsername(String username) {
        logger.info("Deleting trainee profile with username: {}", username);

        // Get trainee first to access trainings before deletion
        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.warn("Trainee profile not found for deletion: {}", username);
            return false;
        }

        Trainee trainee = traineeOpt.get();

        // Get all trainings for this trainee BEFORE deletion (they will be cascade deleted)
        List<model.Training> trainings = trainingService.getTrainingsByTraineeId(trainee.getId());
        logger.info("Found {} trainings for trainee {} that will be deleted", trainings.size(), username);

        // Extract trainer information BEFORE deletion (while Hibernate session is still open)
        // Store training data needed for workload notifications
        List<TrainingWorkloadData> workloadDataList = trainings.stream()
                .map(training -> {
                    try {
                        model.Trainer trainer = training.getTrainer(); // Access lazy trainer while session is open
                        if (trainer != null) {
                            return new TrainingWorkloadData(
                                    trainer.getUsername(),
                                    trainer.getFirstName(),
                                    trainer.getLastName(),
                                    trainer.isActive(),
                                    training.getTrainingDate(),
                                    training.getTrainingDuration());
                        }
                    } catch (Exception e) {
                        logger.warn(
                                "Failed to extract trainer info for training ID: {}. Skipping workload notification.",
                                training.getId(), e);
                    }
                    return null;
                })
                .filter(data -> data != null)
                .toList();

        // Delete the trainee (cascade will delete trainings)
        boolean deleted = traineeDao.deleteByUsername(username);

        if (deleted) {
            logger.info("Trainee profile and associated trainings deleted successfully: {}", username);

            // Notify workload service about each deleted training using pre-extracted data
            for (TrainingWorkloadData workloadData : workloadDataList) {
                try {
                    dto.request.WorkloadRequest workloadRequest = new dto.request.WorkloadRequest(
                            workloadData.trainerUsername,
                            workloadData.trainerFirstName,
                            workloadData.trainerLastName,
                            workloadData.trainerIsActive,
                            workloadData.trainingDate,
                            workloadData.trainingDuration,
                            "DELETE");
                    workloadClient.sendWorkloadRequest(workloadRequest);
                    logger.debug("Notified workload service about deleted training for trainer: {}",
                            workloadData.trainerUsername);
                } catch (Exception e) {
                    logger.error("Failed to notify workload service about deleted training for trainer: {}. " +
                            "Trainee was deleted but workload may be inconsistent.",
                            workloadData.trainerUsername, e);
                    // Don't fail - workload service failure shouldn't break trainee deletion
                }
            }
        } else {
            logger.warn("Failed to delete trainee profile: {}", username);
        }

        return deleted;
    }

    /**
     * Helper class to store training workload data extracted before entity
     * deletion.
     * This avoids lazy loading issues after the Hibernate session is closed.
     */
    private static class TrainingWorkloadData {
        final String trainerUsername;
        final String trainerFirstName;
        final String trainerLastName;
        final boolean trainerIsActive;
        final LocalDate trainingDate;
        final Integer trainingDuration;

        TrainingWorkloadData(String trainerUsername, String trainerFirstName, String trainerLastName,
                boolean trainerIsActive, LocalDate trainingDate, Integer trainingDuration) {
            this.trainerUsername = trainerUsername;
            this.trainerFirstName = trainerFirstName;
            this.trainerLastName = trainerLastName;
            this.trainerIsActive = trainerIsActive;
            this.trainingDate = trainingDate;
            this.trainingDuration = trainingDuration;
        }
    }

    /**
     * Activate trainee profile
     *
     * @param username trainee's username
     * @return updated Trainee
     */
    public Trainee activateTrainee(String username) {
        logger.info("Activating trainee: {}", username);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.error("Trainee with username: {} not found", username);
            throw new IllegalArgumentException("Trainee not found: " + username);
        }

        Trainee trainee = traineeOpt.get();
        trainee.setActive(true);

        Trainee updated = traineeDao.update(trainee);
        logger.info("Trainee {} activated successfully", username);
        return updated;
    }

    /**
     * Deactivate trainee profile
     *
     * @param username trainee's username
     * @return updated Trainee
     */
    public Trainee deactivateTrainee(String username) {
        logger.info("Deactivating trainee: {}", username);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.error("Trainee with username: {} not found", username);
            throw new IllegalArgumentException("Trainee not found: " + username);
        }

        Trainee trainee = traineeOpt.get();
        trainee.setActive(false);

        Trainee updated = traineeDao.update(trainee);
        logger.info("Trainee {} deactivated successfully", username);
        return updated;
    }

    /**
     * Change trainee password
     *
     * @param username    trainee's username
     * @param oldPassword old password
     * @param newPassword new password
     * @return true if password changed successfully
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        logger.info("Changing password for trainee: {}", username);

        // Authenticate
        if (!authenticateTrainee(username, oldPassword)) {
            logger.error("Authentication failed for trainee: {}", username);
            throw new IllegalArgumentException("Invalid credentials");
        }

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.error("Trainee with username: {} not found", username);
            return false;
        }

        Trainee trainee = traineeOpt.get();
        trainee.setPassword(passwordEncoder.encode(newPassword));
        traineeDao.update(trainee);

        logger.info("Password changed successfully for trainee: {}", username);
        return true;
    }

    /**
     * Authenticate trainee (username and password matching)
     *
     * @param username trainee's username
     * @param password trainee's password
     * @return true if authenticated, false otherwise
     */
    public boolean authenticateTrainee(String username, String password) {
        logger.debug("Authenticating trainee: {}", username);

        Optional<Trainee> traineeOpt = traineeDao.findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.warn("Trainee not found for authentication: {}", username);
            return false;
        }

        Trainee trainee = traineeOpt.get();
        boolean authenticated = password != null && passwordEncoder.matches(password, trainee.getPassword());

        if (authenticated) {
            logger.debug("Trainee authenticated successfully: {}", username);
        } else {
            logger.warn("Authentication failed for trainee: {}", username);
        }

        return authenticated;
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
     * Get trainers not assigned to trainee
     *
     * @param traineeUsername trainee's username
     * @return list of unassigned trainers
     */
    public List<Trainer> getUnassignedTrainers(String traineeUsername) {
        logger.info("Getting unassigned trainers for trainee: {}", traineeUsername);
        return traineeDao.findUnassignedTrainers(traineeUsername);
    }

    /**
     * Update trainee's trainers list
     *
     * @param traineeUsername  trainee's username
     * @param trainerUsernames list of trainer usernames to assign
     * @return list of assigned trainers
     */
    public List<Trainer> updateTrainersList(String traineeUsername, List<String> trainerUsernames) {
        logger.info("Updating trainers list for trainee: {}", traineeUsername);

        // Verify trainee exists
        traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + traineeUsername));

        traineeDao.updateTrainersList(traineeUsername, trainerUsernames);
        logger.info("Trainers list updated for trainee: {}", traineeUsername);

        // Re-fetch the trainee to get the updated trainers list from the DB
        Trainee updatedTrainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found after update: " + traineeUsername));
        return new java.util.ArrayList<>(updatedTrainee.getTrainers());
    }

    /**
     * Get a trainee profile by ID
     *
     * @param id trainee ID
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeById(Long id) {
        logger.debug("Retrieving trainee profile with ID: {}", id);
        return traineeDao.findById(id);
    }

    /**
     * Get a trainee profile by username
     *
     * @param username trainee username
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeByUsername(String username) {
        logger.debug("Retrieving trainee profile with username: {}", username);
        return traineeDao.findByUsername(username);
    }

    /**
     * Get all trainee profiles
     *
     * @return list of all trainees
     */
    public List<Trainee> getAllTrainees() {
        logger.debug("Retrieving all trainee profiles");
        return traineeDao.findAll();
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
        return Collections.emptyList();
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
