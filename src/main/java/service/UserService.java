package service;

import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import storage.Storage;
import util.PasswordGenerator;
import util.UsernameGenerator;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for managing User operations
 * Ensures global username uniqueness across all entity types (Trainee, Trainer)
 */
@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final Storage storage;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    @Autowired
    public UserService(Storage storage,
            UsernameGenerator usernameGenerator,
            PasswordGenerator passwordGenerator) {
        this.storage = storage;
        this.usernameGenerator = usernameGenerator;
        this.passwordGenerator = passwordGenerator;
        logger.info("UserService initialized");
    }

    /**
     * Create a new User with guaranteed unique username across all entities
     *
     * @param firstName first name
     * @param lastName  last name
     * @param isActive  active status
     * @return created User with unique username and generated password
     */
    public User createUser(String firstName, String lastName, Boolean isActive) {
        logger.debug("Creating user for: {} {}", firstName, lastName);

        // Validate inputs
        validateUserInputs(firstName, lastName);

        // Get all existing usernames globally (from both Trainees and Trainers)
        Set<String> existingUsernames = getAllExistingUsernames();

        // Generate unique username and password
        String username = UsernameGenerator.generateUsername(firstName, lastName, existingUsernames);
        String password = passwordGenerator.generatePassword();

        // Create User object
        User user = new User(firstName, lastName, username, password, isActive);

        logger.debug("User created with username: {}", username);
        return user;
    }

    /**
     * Get all existing usernames from BOTH Trainees and Trainers
     * This ensures global uniqueness across all entity types
     *
     * @return set of all existing usernames
     */
    public Set<String> getAllExistingUsernames() {
        Set<String> usernames = storage.getTraineeStorage().values().stream()
                .map(trainee -> trainee.getUser().getUsername())
                .collect(Collectors.toSet());

        // Add trainer usernames to the same set
        usernames.addAll(storage.getTrainerStorage().values().stream()
                .map(trainer -> trainer.getUser().getUsername())
                .collect(Collectors.toSet()));

        logger.trace("Retrieved {} existing usernames globally", usernames.size());
        return usernames;
    }

    /**
     * Validate user input fields
     *
     * @param firstName first name
     * @param lastName  last name
     */
    private void validateUserInputs(String firstName, String lastName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
    }

    /**
     * Check if a username exists globally
     *
     * @param username username to check
     * @return true if username exists, false otherwise
     */
    public boolean usernameExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return getAllExistingUsernames().contains(username);
    }
}
