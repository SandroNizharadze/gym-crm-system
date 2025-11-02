package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Utility class to generate unique usernames
 */
@Component
public class UsernameGenerator {

    private static final Logger logger = LoggerFactory.getLogger(UsernameGenerator.class);

    /**
     * Generate a unique username based on first and last name
     * If username already exists, append a serial number
     *
     *
     * @param firstName the first name of the user
     * @param lastName the last name of user
     * @param existingUsernames set of existing usernames to ensure uniqueness
     * @return unique username
     */
    public static String generateUsername(String firstName, String lastName, Set<String> existingUsernames) {
        if (firstName == null || lastName == null || firstName.trim().isEmpty() || lastName.trim().isEmpty()) {
            logger.error("Cannot generate username: firstName or lastName is null or empty");
            throw new IllegalArgumentException("First name and last name cannot be null or empty");
        }

        String baseUsername = firstName.trim() + lastName.trim();
        String username = baseUsername;

        int serialNumber = 1;

        logger.debug("Generating username for {} {}", firstName, lastName);

        while (existingUsernames.contains(username)) {
            username = baseUsername + serialNumber;
            serialNumber++;
        }

        logger.debug("List of existing usernames: {}", existingUsernames);

        if (serialNumber == 2)
        logger.debug("Username {} already exists; hence generated username: {}", baseUsername, username);
        else if (serialNumber > 2) {
            logger.debug("Usernames from {} to {}{} already exists; hence generated username: {}",
                    baseUsername, baseUsername, serialNumber - 1, username);
        } else {
            logger.info("Generated username: {}", username);
        }
        return username;
    }
}
