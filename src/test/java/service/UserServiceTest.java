package service;

import model.Trainee;
import model.Trainer;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storage.Storage;
import util.PasswordGenerator;
import util.UsernameGenerator;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService
 * Tests global username uniqueness across Trainees and Trainers
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private Storage storage;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private UserService userService;

    private Map<Long, Trainee> traineeStorage;
    private Map<Long, Trainer> trainerStorage;

    @BeforeEach
    void setUp() {
        traineeStorage = new HashMap<>();
        trainerStorage = new HashMap<>();

        // Setup mock storage to return our test data
        when(storage.getTraineeStorage()).thenReturn(traineeStorage);
        when(storage.getTrainerStorage()).thenReturn(trainerStorage);
    }

    @Test
    void testCreateUser_Success() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        Boolean isActive = true;
        String expectedUsername = "JohnDoe";
        String expectedPassword = "Pass123456";

        when(usernameGenerator.generateUsername(eq(firstName), eq(lastName), any(Set.class)))
                .thenReturn(expectedUsername);
        when(passwordGenerator.generatePassword()).thenReturn(expectedPassword);

        // When
        User user = userService.createUser(firstName, lastName, isActive);

        // Then
        assertNotNull(user);
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
        assertEquals(expectedUsername, user.getUsername());
        assertEquals(expectedPassword, user.getPassword());
        assertTrue(user.isActive());

        verify(usernameGenerator).generateUsername(eq(firstName), eq(lastName), any(Set.class));
        verify(passwordGenerator).generatePassword();
    }

    @Test
    void testCreateUser_WithInactive() {
        // Given
        String firstName = "Jane";
        String lastName = "Smith";
        Boolean isActive = false;

        when(usernameGenerator.generateUsername(anyString(), anyString(), any(Set.class)))
                .thenReturn("JaneSmith");
        when(passwordGenerator.generatePassword()).thenReturn("Password123");

        // When
        User user = userService.createUser(firstName, lastName, isActive);

        // Then
        assertNotNull(user);
        assertFalse(user.isActive());
    }

    @Test
    void testCreateUser_NullFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(null, "Doe", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), any(Set.class));
        verify(passwordGenerator, never()).generatePassword();
    }

    @Test
    void testCreateUser_EmptyFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("  ", "Doe", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateUser_NullLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John", null, true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateUser_EmptyLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John", "", true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetAllExistingUsernames_EmptyStorage() {
        // When
        Set<String> usernames = userService.getAllExistingUsernames();

        // Then
        assertNotNull(usernames);
        assertTrue(usernames.isEmpty());
    }

    @Test
    void testGetAllExistingUsernames_OnlyTrainees() {
        // Given
        User user1 = new User("John", "Doe", "JohnDoe", "pass1", true);
        User user2 = new User("Jane", "Smith", "JaneSmith", "pass2", true);

        Trainee trainee1 = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address1");
        Trainee trainee2 = new Trainee(2L, "Jane", "Smith", "JaneSmith", "pass2", true, LocalDate.now(), "Address2");

        traineeStorage.put(1L, trainee1);
        traineeStorage.put(2L, trainee2);

        // When
        Set<String> usernames = userService.getAllExistingUsernames();

        // Then
        assertNotNull(usernames);
        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("JohnDoe"));
        assertTrue(usernames.contains("JaneSmith"));
    }

    @Test
    void testGetAllExistingUsernames_OnlyTrainers() {
        // Given
        User user1 = new User("Bob", "Johnson", "BobJohnson", "pass1", true);
        User user2 = new User("Alice", "Williams", "AliceWilliams", "pass2", true);

        Trainer trainer1 = new Trainer(1L, "Bob", "Johnson", "BobJohnson", "pass1", true, "Yoga");
        Trainer trainer2 = new Trainer(2L, "Alice", "Williams", "AliceWilliams", "pass2", true, "Cardio");

        trainerStorage.put(1L, trainer1);
        trainerStorage.put(2L, trainer2);

        // When
        Set<String> usernames = userService.getAllExistingUsernames();

        // Then
        assertNotNull(usernames);
        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("BobJohnson"));
        assertTrue(usernames.contains("AliceWilliams"));
    }

    @Test
    void testGetAllExistingUsernames_BothTraineesAndTrainers() {
        // Given
        User traineeUser = new User("John", "Doe", "JohnDoe", "pass1", true);
        User trainerUser = new User("Jane", "Smith", "JaneSmith", "pass2", true);

        Trainee trainee = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address1");
        Trainer trainer = new Trainer(1L, "Jane", "Smith", "JaneSmith", "pass2", true, "Yoga");

        traineeStorage.put(1L, trainee);
        trainerStorage.put(1L, trainer);

        // When
        Set<String> usernames = userService.getAllExistingUsernames();

        // Then
        assertNotNull(usernames);
        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("JohnDoe"));
        assertTrue(usernames.contains("JaneSmith"));
    }

    @Test
    void testGetAllExistingUsernames_GlobalUniqueness() {
        // Given - Same name for Trainee and Trainer (should have different usernames)
        User traineeUser = new User("John", "Doe", "JohnDoe", "pass1", true);
        User trainerUser = new User("John", "Doe", "JohnDoe1", "pass2", true);

        Trainee trainee = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address1");
        Trainer trainer = new Trainer(1L, "John", "Doe", "JohnDoe1", "pass2", true, "Yoga");

        traineeStorage.put(1L, trainee);
        trainerStorage.put(1L, trainer);

        // When
        Set<String> usernames = userService.getAllExistingUsernames();

        // Then - Both usernames should be present
        assertNotNull(usernames);
        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("JohnDoe"));
        assertTrue(usernames.contains("JohnDoe1"));
    }

    @Test
    void testUsernameExists_True() {
        // Given
        User user = new User("John", "Doe", "JohnDoe", "pass1", true);
        Trainee trainee = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address1");
        traineeStorage.put(1L, trainee);

        // When
        boolean exists = userService.usernameExists("JohnDoe");

        // Then
        assertTrue(exists);
    }

    @Test
    void testUsernameExists_False() {
        // Given
        User user = new User("John", "Doe", "JohnDoe", "pass1", true);
        Trainee trainee = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address1");
        traineeStorage.put(1L, trainee);

        // When
        boolean exists = userService.usernameExists("NonExistent");

        // Then
        assertFalse(exists);
    }

    @Test
    void testUsernameExists_NullUsername() {
        // When
        boolean exists = userService.usernameExists(null);

        // Then
        assertFalse(exists);
    }

    @Test
    void testUsernameExists_EmptyUsername() {
        // When
        boolean exists = userService.usernameExists("");

        // Then
        assertFalse(exists);
    }

    @Test
    void testUsernameExists_InTrainerStorage() {
        // Given
        User user = new User("Jane", "Smith", "JaneSmith", "pass1", true);
        Trainer trainer = new Trainer(1L, "Jane", "Smith", "JaneSmith", "pass1", true, "Yoga");
        trainerStorage.put(1L, trainer);

        // When
        boolean exists = userService.usernameExists("JaneSmith");

        // Then
        assertTrue(exists);
    }

    @Test
    void testCreateUser_ChecksGlobalUsernames() {
        // Given - Add existing trainee with username "JohnDoe"
        User existingUser = new User("John", "Doe", "JohnDoe", "pass1", true);
        Trainee existingTrainee = new Trainee(1L, "John", "Doe", "JohnDoe", "pass1", true, LocalDate.now(), "Address");
        traineeStorage.put(1L, existingTrainee);

        // Mock behavior: when creating new trainer with same name, should pass existing
        // usernames
        when(usernameGenerator.generateUsername(eq("John"), eq("Doe"), argThat(set -> set.contains("JohnDoe"))))
                .thenReturn("JohnDoe1");
        when(passwordGenerator.generatePassword()).thenReturn("NewPass123");

        // When - Try to create another user with same name
        User newUser = userService.createUser("John", "Doe", true);

        // Then
        assertEquals("JohnDoe1", newUser.getUsername());
        verify(usernameGenerator).generateUsername(eq("John"), eq("Doe"),
                argThat(set -> set.contains("JohnDoe") && set.size() == 1));
    }
}
