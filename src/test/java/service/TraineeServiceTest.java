package service;

import dao.TraineeDao;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TraineeService
 * Tests trainee CRUD operations and UserService integration
 */
@ExtendWith(MockitoExtension.class)
class TraineeServiceTest {

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TraineeService traineeService;

    private User testUser;
    private Trainee testTrainee;

    @BeforeEach
    void setUp() {
        testUser = new User("John", "Doe", "John.Doe", "Pass123456", true);
        testTrainee = new Trainee(1L, "John", "Doe", "John.Doe", "Pass123456", true,
                LocalDate.of(1990, 5, 15), "123 Main St");

        // passwordEncoder stubs used by createTrainee, authenticateTrainee, changePassword
        lenient().when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedHash");
        lenient().when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
    }

    @Test
    void testCreateTrainee_Success() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        LocalDate dateOfBirth = LocalDate.of(1990, 5, 15);
        String address = "123 Main St";
        Boolean isActive = true;

        when(userService.createUser(firstName, lastName, isActive)).thenReturn(testUser);
        when(traineeDao.create(any(Trainee.class))).thenReturn(testTrainee);

        // When
        Trainee result = traineeService.createTrainee(firstName, lastName, dateOfBirth, address, isActive);

        // Then
        assertNotNull(result);
        assertEquals(testTrainee.getId(), result.getId());
        assertEquals(dateOfBirth, result.getDateOfBirth());
        assertEquals(address, result.getAddress());

        verify(userService).createUser(firstName, lastName, isActive);
        verify(traineeDao).create(argThat(trainee -> trainee.getUsername().equals(testUser.getUsername()) &&
                trainee.getDateOfBirth().equals(dateOfBirth) &&
                trainee.getAddress().equals(address)));
    }

    @Test
    void testCreateTrainee_NullFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> traineeService.createTrainee(null, "Doe", LocalDate.now(), "Address", true));

        assertEquals("FirstName cannot be null or empty", exception.getMessage());
        verify(userService, never()).createUser(anyString(), anyString(), anyBoolean());
        verify(traineeDao, never()).create(any(Trainee.class));
    }

    @Test
    void testCreateTrainee_EmptyFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> traineeService.createTrainee("  ", "Doe", LocalDate.now(), "Address", true));

        assertEquals("FirstName cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainee_NullLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> traineeService.createTrainee("John", null, LocalDate.now(), "Address", true));

        assertEquals("LastName cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainee_EmptyLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> traineeService.createTrainee("John", "", LocalDate.now(), "Address", true));

        assertEquals("LastName cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainee_InactiveUser() {
        // Given
        String firstName = "Jane";
        String lastName = "Smith";
        LocalDate dateOfBirth = LocalDate.of(1995, 3, 20);
        String address = "456 Elm St";
        Boolean isActive = false;

        User inactiveUser = new User(firstName, lastName, "Jane.Smith", "Pass789", false);
        Trainee inactiveTrainee = new Trainee(2L, firstName, lastName, "Jane.Smith", "Pass789", false,
                dateOfBirth, address);

        when(userService.createUser(firstName, lastName, isActive)).thenReturn(inactiveUser);
        when(traineeDao.create(any(Trainee.class))).thenReturn(inactiveTrainee);

        // When
        Trainee result = traineeService.createTrainee(firstName, lastName, dateOfBirth, address, isActive);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());
        verify(userService).createUser(firstName, lastName, false);
    }

    @Test
    void testUpdateTrainee_Success() {
        // Given
        Long traineeId = 1L;
        String firstName = "John";
        String lastName = "Doe";
        LocalDate dateOfBirth = LocalDate.of(1990, 5, 15);
        String newAddress = "999 Updated St";
        Boolean isActive = true;

        when(traineeDao.findById(traineeId)).thenReturn(Optional.of(testTrainee));
        when(traineeDao.update(any(Trainee.class))).thenReturn(testTrainee);

        // When
        Trainee result = traineeService.updateTrainee(traineeId, firstName, lastName, dateOfBirth, newAddress,
                isActive);

        // Then
        assertNotNull(result);
        verify(traineeDao).update(argThat(trainee -> trainee.getId().equals(traineeId) &&
                trainee.getDateOfBirth().equals(dateOfBirth) &&
                trainee.getAddress().equals(newAddress)));
    }

    @Test
    void testUpdateTrainee_NullId() {
        // Given - no setup needed

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.updateTrainee(null, "John", "Doe",
                        LocalDate.now(), "Address", true));

        verify(traineeDao, never()).update(any(Trainee.class));
    }

    @Test
    void testUpdateTrainee_InvalidFirstName_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.updateTrainee(1L, "", "Doe", LocalDate.now(), "Address", true));

        verify(traineeDao, never()).update(any(Trainee.class));
    }

    @Test
    void testDeleteTrainee_Success() {
        // Given
        Long traineeId = 1L;
        when(traineeDao.delete(traineeId)).thenReturn(true);

        // When
        boolean result = traineeService.deleteTrainee(traineeId);

        // Then
        assertTrue(result);
        verify(traineeDao).delete(traineeId);
    }

    @Test
    void testDeleteTrainee_NotFound() {
        // Given
        Long traineeId = 999L;
        when(traineeDao.delete(traineeId)).thenReturn(false);

        // When
        boolean result = traineeService.deleteTrainee(traineeId);

        // Then
        assertFalse(result);
        verify(traineeDao).delete(traineeId);
    }

    @Test
    void testGetTraineeById_Found() {
        // Given
        Long traineeId = 1L;
        when(traineeDao.findById(traineeId)).thenReturn(Optional.of(testTrainee));

        // When
        Optional<Trainee> result = traineeService.getTraineeById(traineeId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
        verify(traineeDao).findById(traineeId);
    }

    @Test
    void testGetTraineeById_NotFound() {
        // Given
        Long traineeId = 999L;
        when(traineeDao.findById(traineeId)).thenReturn(Optional.empty());

        // When
        Optional<Trainee> result = traineeService.getTraineeById(traineeId);

        // Then
        assertFalse(result.isPresent());
        verify(traineeDao).findById(traineeId);
    }

    @Test
    void testGetTraineeByUsername_Found() {
        // Given
        String username = "John.Doe";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));

        // When
        Optional<Trainee> result = traineeService.getTraineeByUsername(username);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
        verify(traineeDao).findByUsername(username);
    }

    @Test
    void testGetTraineeByUsername_NotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.empty());

        // When
        Optional<Trainee> result = traineeService.getTraineeByUsername(username);

        // Then
        assertFalse(result.isPresent());
        verify(traineeDao).findByUsername(username);
    }

    @Test
    void testGetAllTrainees() {
        // Given
        User user2 = new User("Jane", "Smith", "Jane.Smith", "Pass789", true);
        Trainee trainee2 = new Trainee(2L, "Jane", "Smith", "Jane.Smith", "Pass789", true,
                LocalDate.of(1995, 3, 20), "456 Elm St");
        List<Trainee> trainees = Arrays.asList(testTrainee, trainee2);

        when(traineeDao.findAll()).thenReturn(trainees);

        // When
        List<Trainee> result = traineeService.getAllTrainees();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(testTrainee));
        assertTrue(result.contains(trainee2));
        verify(traineeDao).findAll();
    }

    @Test
    void testGetAllTrainees_EmptyList() {
        // Given
        when(traineeDao.findAll()).thenReturn(Arrays.asList());

        // When
        List<Trainee> result = traineeService.getAllTrainees();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(traineeDao).findAll();
    }

    @Test
    void testDeleteTraineeByUsername_Success() {
        // Given
        String username = "John.Doe";
        when(traineeDao.deleteByUsername(username)).thenReturn(true);

        // When
        boolean result = traineeService.deleteTraineeByUsername(username);

        // Then
        assertTrue(result);
        verify(traineeDao).deleteByUsername(username);
    }

    @Test
    void testDeleteTraineeByUsername_NotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.deleteByUsername(username)).thenReturn(false);

        // When
        boolean result = traineeService.deleteTraineeByUsername(username);

        // Then
        assertFalse(result);
        verify(traineeDao).deleteByUsername(username);
    }

    @Test
    void testActivateTrainee_Success() {
        // Given
        String username = "John.Doe";
        testTrainee.setActive(false); // Start as inactive
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(traineeDao.update(any(Trainee.class))).thenReturn(testTrainee);

        // When
        Trainee result = traineeService.activateTrainee(username);

        // Then
        assertNotNull(result);
        verify(traineeDao).update(argThat(trainee -> trainee.isActive()));
    }

    @Test
    void testActivateTrainee_NotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.activateTrainee(username));
        verify(traineeDao, never()).update(any());
    }

    @Test
    void testDeactivateTrainee_Success() {
        // Given
        String username = "John.Doe";
        testTrainee.setActive(true); // Start as active
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(traineeDao.update(any(Trainee.class))).thenReturn(testTrainee);

        // When
        Trainee result = traineeService.deactivateTrainee(username);

        // Then
        assertNotNull(result);
        verify(traineeDao).update(argThat(trainee -> !trainee.isActive()));
    }

    @Test
    void testChangePassword_Success() {
        // Given
        String username = "John.Doe";
        String oldPassword = "Pass123456";
        String newPassword = "NewPass789";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(passwordEncoder.matches(oldPassword, testTrainee.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("$2a$10$newEncodedHash");
        when(traineeDao.update(any(Trainee.class))).thenReturn(testTrainee);

        // When
        boolean result = traineeService.changePassword(username, oldPassword, newPassword);

        // Then
        assertTrue(result);
        verify(traineeDao).update(any(Trainee.class));
    }

    @Test
    void testChangePassword_WrongOldPassword() {
        // Given
        String username = "John.Doe";
        String wrongOldPassword = "WrongPass";
        String newPassword = "NewPass789";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.changePassword(username, wrongOldPassword, newPassword));
        verify(traineeDao, never()).update(any());
    }

    @Test
    void testChangePassword_TraineeNotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.changePassword(username, "oldPass", "newPass"));
    }

    @Test
    void testAuthenticateTrainee_Success() {
        // Given
        String username = "John.Doe";
        String password = "Pass123456";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(passwordEncoder.matches(password, testTrainee.getPassword())).thenReturn(true);

        // When
        boolean result = traineeService.authenticateTrainee(username, password);

        // Then
        assertTrue(result);
    }

    @Test
    void testAuthenticateTrainee_WrongPassword() {
        // Given
        String username = "John.Doe";
        String wrongPassword = "WrongPassword";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(passwordEncoder.matches(wrongPassword, testTrainee.getPassword())).thenReturn(false);

        // When
        boolean result = traineeService.authenticateTrainee(username, wrongPassword);

        // Then
        assertFalse(result);
    }

    @Test
    void testAuthenticateTrainee_NotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.empty());

        // When
        boolean result = traineeService.authenticateTrainee(username, "anyPassword");

        // Then
        assertFalse(result);
    }

    @Test
    void testGetUnassignedTrainers_Success() {
        // Given
        String traineeUsername = "John.Doe";
        TrainingType yogaType = new TrainingType("Yoga");
        Trainer trainer1 = new Trainer("Jane", "Coach", "Jane.Coach", "pass", true, yogaType);
        Trainer trainer2 = new Trainer("Bob", "Instructor", "Bob.Instructor", "pass", true, yogaType);
        List<Trainer> unassignedTrainers = Arrays.asList(trainer1, trainer2);

        when(traineeDao.findUnassignedTrainers(traineeUsername)).thenReturn(unassignedTrainers);

        // When
        List<Trainer> result = traineeService.getUnassignedTrainers(traineeUsername);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(traineeDao).findUnassignedTrainers(traineeUsername);
    }

    @Test
    void testUpdateTrainersList_Success() {
        // Given
        String traineeUsername = "John.Doe";
        List<String> trainerUsernames = Arrays.asList("Trainer1", "Trainer2");

        when(traineeDao.findByUsername(traineeUsername)).thenReturn(Optional.of(testTrainee));

        // When
        List<Trainer> result = traineeService.updateTrainersList(traineeUsername, trainerUsernames);

        // Then
        // findByUsername is called twice: once to verify, once to re-fetch after update
        verify(traineeDao, times(2)).findByUsername(traineeUsername);
        verify(traineeDao).updateTrainersList(traineeUsername, trainerUsernames);
        assertNotNull(result);
    }

    @Test
    void testUpdateTraineeByUsername_Success() {
        // Given
        String username = "John.Doe";
        String firstName = "Johnny";
        String lastName = "Doe";
        LocalDate dateOfBirth = LocalDate.of(1990, 5, 15);
        String address = "999 Updated St";
        Boolean isActive = true;

        when(traineeDao.findByUsername(username)).thenReturn(Optional.of(testTrainee));
        when(traineeDao.update(any(Trainee.class))).thenReturn(testTrainee);

        // When
        Trainee result = traineeService.updateTraineeByUsername(username, firstName, lastName,
                dateOfBirth, address, isActive);

        // Then
        assertNotNull(result);
        verify(traineeDao).update(argThat(trainee -> trainee.getUsername().equals(username) &&
                trainee.getFirstName().equals(firstName) &&
                trainee.getAddress().equals(address)));
    }

    @Test
    void testUpdateTraineeByUsername_NotFound() {
        // Given
        String username = "NonExistent";
        when(traineeDao.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> traineeService.updateTraineeByUsername(username, "John", "Doe",
                        LocalDate.now(), "Address", true));
        verify(traineeDao, never()).update(any());
    }
}
