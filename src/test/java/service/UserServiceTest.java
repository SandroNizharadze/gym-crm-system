package service;

import dao.TraineeDao;
import dao.TrainerDao;
import model.Trainee;
import model.Trainer;
import model.TrainingType;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import util.PasswordGenerator;
import util.UsernameGenerator;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService
 * Tests global username uniqueness across Trainees and Trainers via DB (DAOs)
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UsernameGenerator usernameGenerator;

    @Mock
    private PasswordGenerator passwordGenerator;

    @InjectMocks
    private UserService userService;

    private TrainingType yogaType;

    @BeforeEach
    void setUp() {
        yogaType = new TrainingType(1L, "Yoga");

        // Default: empty DB
        lenient().when(traineeDao.findAll()).thenReturn(Collections.emptyList());
        lenient().when(trainerDao.findAll()).thenReturn(Collections.emptyList());
    }

    @Test
    void testCreateUser_Success() {
        String expectedUsername = "John.Doe";
        String expectedPassword = "Pass123456";

        when(usernameGenerator.generateUsername(eq("John"), eq("Doe"), anySet()))
                .thenReturn(expectedUsername);
        when(passwordGenerator.generatePassword()).thenReturn(expectedPassword);

        User user = userService.createUser("John", "Doe", true);

        assertNotNull(user);
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals(expectedUsername, user.getUsername());
        assertEquals(expectedPassword, user.getPassword());
        assertTrue(user.isActive());

        verify(usernameGenerator).generateUsername(eq("John"), eq("Doe"), anySet());
        verify(passwordGenerator).generatePassword();
    }

    @Test
    void testCreateUser_WithInactive() {
        when(usernameGenerator.generateUsername(eq("Jane"), eq("Smith"), anySet()))
                .thenReturn("Jane.Smith");
        when(passwordGenerator.generatePassword()).thenReturn("Password123");

        User user = userService.createUser("Jane", "Smith", false);

        assertNotNull(user);
        assertFalse(user.isActive());
    }

    @Test
    void testCreateUser_NullFirstName_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(null, "Doe", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
        verify(usernameGenerator, never()).generateUsername(anyString(), anyString(), anySet());
        verify(passwordGenerator, never()).generatePassword();
    }

    @Test
    void testCreateUser_EmptyFirstName_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("  ", "Doe", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateUser_NullLastName_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John", null, true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateUser_EmptyLastName_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("John", "", true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetAllExistingUsernames_EmptyDB() {
        Set<String> usernames = userService.getAllExistingUsernames();

        assertNotNull(usernames);
        assertTrue(usernames.isEmpty());
    }

    @Test
    void testGetAllExistingUsernames_OnlyTrainees() {
        Trainee trainee1 = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address1");
        Trainee trainee2 = new Trainee(2L, "Jane", "Smith", "Jane.Smith", "pass2", true, LocalDate.now(), "Address2");

        when(traineeDao.findAll()).thenReturn(List.of(trainee1, trainee2));

        Set<String> usernames = userService.getAllExistingUsernames();

        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("John.Doe"));
        assertTrue(usernames.contains("Jane.Smith"));
    }

    @Test
    void testGetAllExistingUsernames_OnlyTrainers() {
        Trainer trainer1 = new Trainer(1L, "Bob", "Johnson", "Bob.Johnson", "pass1", true, yogaType);
        Trainer trainer2 = new Trainer(2L, "Alice", "Williams", "Alice.Williams", "pass2", true, yogaType);

        when(trainerDao.findAll()).thenReturn(List.of(trainer1, trainer2));

        Set<String> usernames = userService.getAllExistingUsernames();

        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("Bob.Johnson"));
        assertTrue(usernames.contains("Alice.Williams"));
    }

    @Test
    void testGetAllExistingUsernames_BothTraineesAndTrainers() {
        Trainee trainee = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address1");
        Trainer trainer = new Trainer(1L, "Jane", "Smith", "Jane.Smith", "pass2", true, yogaType);

        when(traineeDao.findAll()).thenReturn(List.of(trainee));
        when(trainerDao.findAll()).thenReturn(List.of(trainer));

        Set<String> usernames = userService.getAllExistingUsernames();

        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("John.Doe"));
        assertTrue(usernames.contains("Jane.Smith"));
    }

    @Test
    void testGetAllExistingUsernames_GlobalUniqueness() {
        Trainee trainee = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address1");
        Trainer trainer = new Trainer(1L, "John", "Doe", "John.Doe1", "pass2", true, yogaType);

        when(traineeDao.findAll()).thenReturn(List.of(trainee));
        when(trainerDao.findAll()).thenReturn(List.of(trainer));

        Set<String> usernames = userService.getAllExistingUsernames();

        assertEquals(2, usernames.size());
        assertTrue(usernames.contains("John.Doe"));
        assertTrue(usernames.contains("John.Doe1"));
    }

    @Test
    void testUsernameExists_True() {
        Trainee trainee = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address1");
        when(traineeDao.findAll()).thenReturn(List.of(trainee));

        assertTrue(userService.usernameExists("John.Doe"));
    }

    @Test
    void testUsernameExists_False() {
        Trainee trainee = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address1");
        when(traineeDao.findAll()).thenReturn(List.of(trainee));

        assertFalse(userService.usernameExists("NonExistent"));
    }

    @Test
    void testUsernameExists_NullUsername() {
        assertFalse(userService.usernameExists(null));
    }

    @Test
    void testUsernameExists_EmptyUsername() {
        assertFalse(userService.usernameExists(""));
    }

    @Test
    void testUsernameExists_InTrainerStorage() {
        Trainer trainer = new Trainer(1L, "Jane", "Smith", "Jane.Smith", "pass1", true, yogaType);
        when(trainerDao.findAll()).thenReturn(List.of(trainer));

        assertTrue(userService.usernameExists("Jane.Smith"));
    }

    @Test
    void testCreateUser_ChecksGlobalUsernames() {
        Trainee existingTrainee = new Trainee(1L, "John", "Doe", "John.Doe", "pass1", true, LocalDate.now(), "Address");
        when(traineeDao.findAll()).thenReturn(List.of(existingTrainee));

        when(usernameGenerator.generateUsername(eq("John"), eq("Doe"), anySet()))
                .thenReturn("John.Doe1");
        when(passwordGenerator.generatePassword()).thenReturn("NewPass123");

        User newUser = userService.createUser("John", "Doe", true);

        assertEquals("John.Doe1", newUser.getUsername());
        verify(usernameGenerator).generateUsername(eq("John"), eq("Doe"), anySet());
    }
}
