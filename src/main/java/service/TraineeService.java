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
import util.PasswordGenerator;
import util.UsernameGenerator;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for managing Trainee operations
 */
@Service
@Getter
@Setter
public class TraineeService {

    private static final Logger logger = LoggerFactory.getLogger(TraineeService.class);

    private TraineeDao traineeDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }


    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth,
                                 String address, Boolean isActive) {
        logger.info("Creating trainee profile for: {} {}", firstName, lastName);

        // Validate inputs
        validateTraineeInputs(firstName, lastName);

        // Get existing usernames to ensure uniqueness
        Set<String> existingUsernames = getAllExistingUsernames();

        // Generate username and password
        String username = usernameGenerator.generateUsername(firstName, lastName, existingUsernames);
        String password = passwordGenerator.generatePassword();

        // Create User object
        User user = new User(firstName, lastName, username, password, isActive);

        // Create Trainee object
        Trainee trainee = new Trainee(null, dateOfBirth, address, user);

        // Save trainee
        Trainee createdTrainee = traineeDao.create(trainee);

        logger.info("Trainee profile created successfully with username: {}", username);
        return createdTrainee;
    }

    /**
     * Update an existing trainee profile
     *
     * @param id trainee ID
     * @param firstName first name
     * @param lastName last name
     * @param dateOfBirth date of birth
     * @param address address
     * @param isActive active status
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
        trainee.getUser().setFirstName(firstName);
        trainee.getUser().setLastName(lastName);
        trainee.getUser().setActive(isActive);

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
     * @param id trainee ID
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeById(Long id) {
        logger.info("Retrieving trainee profile with ID: {}", id);
        return traineeDao.findById(id);
    }

    /**
     * Get a trainee profile by username
     * @param username trainee username
     * @return Optional containing the trainee if found
     */
    public Optional<Trainee> getTraineeByUsername(String username) {
        logger.info("Retrieving trainee profile with username: {}", username);
        return traineeDao.findByUsername(username);
    }


    /**
     * Get all trainee profiles
     * @return list of all trainees
     */
    public List<Trainee> getAllTrainees() {
        logger.info("Retrieving all trainee profiles");
        return traineeDao.findAll();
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

    /**
     * Retrieve all existing usernames to ensure uniqueness
     * @return set of existing usernames
     */
    private Set<String> getAllExistingUsernames() {
        return traineeDao.findAll().stream()
                .map(trainee -> trainee.getUser().getUsername())
                .collect(Collectors.toSet());
    }
}
