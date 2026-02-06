package service;

import dao.TrainerDao;
import model.Trainer;
import model.TrainingType;
import model.User;
import service.TrainingTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TrainerService
 * Tests trainer CRUD operations and UserService integration
 */
@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private UserService userService;

    @Mock
    private TrainingTypeService trainingTypeService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TrainerService trainerService;

    private User testUser;
    private Trainer testTrainer;
    private TrainingType yogaType;
    private TrainingType cardioType;
    private TrainingType strengthType;
    private TrainingType pilatesType;

    @BeforeEach
    void setUp() {
        // Setup training types
        yogaType = new TrainingType(1L, "Yoga");
        cardioType = new TrainingType(2L, "Cardio");
        strengthType = new TrainingType(3L, "Strength Training");
        pilatesType = new TrainingType(4L, "Pilates");

        testUser = new User("John", "Doe", "John.Doe", "Pass123456", true);
        testTrainer = new Trainer(1L, "John", "Doe", "John.Doe", "Pass123456", true, yogaType);

        // passwordEncoder stubs used by createTrainer, authenticateTrainer, changePassword
        lenient().when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedHash");
        lenient().when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
    }

    @Test
    void testCreateTrainer_Success() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        String specialization = "Yoga";
        Boolean isActive = true;

        when(userService.createUser(firstName, lastName, isActive)).thenReturn(testUser);
        when(trainingTypeService.getTrainingTypeByName(specialization)).thenReturn(Optional.of(yogaType));
        when(trainerDao.create(any(Trainer.class))).thenReturn(testTrainer);

        // When
        Trainer result = trainerService.createTrainer(firstName, lastName, specialization, isActive);

        // Then
        assertNotNull(result);
        assertEquals(testTrainer.getId(), result.getId());
        assertEquals(testUser.getUsername(), result.getUsername());

        verify(userService).createUser(firstName, lastName, isActive);
        verify(trainerDao).create(any(Trainer.class));
    }

    @Test
    void testCreateTrainer_WithCardioSpecialization() {
        // Given
        String firstName = "Jane";
        String lastName = "Smith";
        String specialization = "Cardio";
        Boolean isActive = true;

        User cardioUser = new User(firstName, lastName, "Jane.Smith", "Pass789", true);
        Trainer cardioTrainer = new Trainer(2L, firstName, lastName, "Jane.Smith", "Pass789", true, cardioType);

        when(userService.createUser(firstName, lastName, isActive)).thenReturn(cardioUser);
        when(trainingTypeService.getTrainingTypeByName(specialization)).thenReturn(Optional.of(cardioType));
        when(trainerDao.create(any(Trainer.class))).thenReturn(cardioTrainer);

        // When
        Trainer result = trainerService.createTrainer(firstName, lastName, specialization, isActive);

        // Then
        assertNotNull(result);
        assertEquals("Jane.Smith", result.getUsername());
    }

    @Test
    void testCreateTrainer_NullFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer(null, "Doe", "Yoga", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
        verify(userService, never()).createUser(anyString(), anyString(), anyBoolean());
        verify(trainerDao, never()).create(any(Trainer.class));
    }

    @Test
    void testCreateTrainer_EmptyFirstName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer("  ", "Doe", "Yoga", true));

        assertEquals("First name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainer_NullLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer("John", null, "Yoga", true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainer_EmptyLastName_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer("John", "", "Yoga", true));

        assertEquals("Last name cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainer_NullSpecialization_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer("John", "Doe", null, true));

        assertEquals("Specialization cannot be null or empty", exception.getMessage());
        verify(userService, never()).createUser(anyString(), anyString(), anyBoolean());
        verify(trainerDao, never()).create(any(Trainer.class));
    }

    @Test
    void testCreateTrainer_EmptySpecialization_ThrowsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainerService.createTrainer("John", "Doe", "  ", true));

        assertEquals("Specialization cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCreateTrainer_InactiveUser() {
        // Given
        String firstName = "Bob";
        String lastName = "Johnson";
        String specialization = "Strength Training";
        Boolean isActive = false;

        User inactiveUser = new User(firstName, lastName, "Bob.Johnson", "Pass999", false);
        Trainer inactiveTrainer = new Trainer(3L, firstName, lastName, "Bob.Johnson", "Pass999", false, strengthType);

        when(userService.createUser(firstName, lastName, isActive)).thenReturn(inactiveUser);
        when(trainingTypeService.getTrainingTypeByName(specialization)).thenReturn(Optional.of(strengthType));
        when(trainerDao.create(any(Trainer.class))).thenReturn(inactiveTrainer);

        // When
        Trainer result = trainerService.createTrainer(firstName, lastName, specialization, isActive);

        // Then
        assertNotNull(result);
        assertFalse(result.isActive());
        verify(userService).createUser(firstName, lastName, false);
    }

    @Test
    void testUpdateTrainer_Success() {
        // Given
        Long trainerId = 1L;
        String firstName = "John";
        String lastName = "Doe";
        String newSpecialization = "Pilates";
        Boolean isActive = true;

        Trainer updatedTrainer = new Trainer(trainerId, firstName, lastName, "John.Doe", "Pass123456", true,
                pilatesType);
        when(trainerDao.findById(trainerId)).thenReturn(Optional.of(testTrainer));
        when(trainingTypeService.getTrainingTypeByName(newSpecialization)).thenReturn(Optional.of(pilatesType));
        when(trainerDao.update(any(Trainer.class))).thenReturn(updatedTrainer);

        // When
        Trainer result = trainerService.updateTrainer(trainerId, firstName, lastName, newSpecialization, isActive);

        // Then
        assertNotNull(result);
        verify(trainerDao).update(any(Trainer.class));
    }

    @Test
    void testUpdateTrainer_InvalidFirstName_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> trainerService.updateTrainer(1L, "", "Doe", "Yoga", true));

        verify(trainerDao, never()).update(any(Trainer.class));
    }

    @Test
    void testUpdateTrainer_InvalidSpecialization_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> trainerService.updateTrainer(1L, "John", "Doe", "", true));

        verify(trainerDao, never()).update(any(Trainer.class));
    }

    @Test
    void testGetTrainerById_Found() {
        // Given
        Long trainerId = 1L;
        when(trainerDao.findById(trainerId)).thenReturn(Optional.of(testTrainer));

        // When
        Optional<Trainer> result = trainerService.getTrainerById(trainerId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTrainer, result.get());
        verify(trainerDao).findById(trainerId);
    }

    @Test
    void testGetTrainerById_NotFound() {
        // Given
        Long trainerId = 999L;
        when(trainerDao.findById(trainerId)).thenReturn(Optional.empty());

        // When
        Optional<Trainer> result = trainerService.getTrainerById(trainerId);

        // Then
        assertFalse(result.isPresent());
        verify(trainerDao).findById(trainerId);
    }

    @Test
    void testGetTrainerByUsername_Found() {
        // Given
        String username = "John.Doe";
        when(trainerDao.findByUsername(username)).thenReturn(Optional.of(testTrainer));

        // When
        Optional<Trainer> result = trainerService.getTrainerByUsername(username);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTrainer, result.get());
        verify(trainerDao).findByUsername(username);
    }

    @Test
    void testGetTrainerByUsername_NotFound() {
        // Given
        String username = "NonExistent";
        when(trainerDao.findByUsername(username)).thenReturn(Optional.empty());

        // When
        Optional<Trainer> result = trainerService.getTrainerByUsername(username);

        // Then
        assertFalse(result.isPresent());
        verify(trainerDao).findByUsername(username);
    }

    @Test
    void testGetAllTrainers() {
        // Given
        Trainer trainer2 = new Trainer(2L, "Jane", "Smith", "Jane.Smith", "Pass789", true, cardioType);
        List<Trainer> trainers = Arrays.asList(testTrainer, trainer2);

        when(trainerDao.findAll()).thenReturn(trainers);

        // When
        List<Trainer> result = trainerService.getAllTrainers();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(testTrainer));
        assertTrue(result.contains(trainer2));
        verify(trainerDao).findAll();
    }

    @Test
    void testGetAllTrainers_EmptyList() {
        // Given
        when(trainerDao.findAll()).thenReturn(Arrays.asList());

        // When
        List<Trainer> result = trainerService.getAllTrainers();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainerDao).findAll();
    }

    @Test
    void testGetAllTrainers_MultipleSpecializations() {
        // Given
        Trainer yogaTrainer = new Trainer(1L, "John", "Doe", "John.Doe", "Pass1", true, yogaType);
        Trainer cardioTrainer = new Trainer(2L, "Jane", "Smith", "Jane.Smith", "Pass2", true, cardioType);
        Trainer strengthTrainer = new Trainer(3L, "Bob", "Johnson", "Bob.Johnson", "Pass3", true, strengthType);

        List<Trainer> trainers = Arrays.asList(yogaTrainer, cardioTrainer, strengthTrainer);
        when(trainerDao.findAll()).thenReturn(trainers);

        // When
        List<Trainer> result = trainerService.getAllTrainers();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    void testDeleteTrainer_Success() {
        // Given
        Long trainerId = 1L;
        when(trainerDao.delete(trainerId)).thenReturn(true);

        // When
        boolean result = trainerService.deleteTrainer(trainerId);

        // Then
        assertTrue(result);
        verify(trainerDao).delete(trainerId);
    }

    @Test
    void testDeleteTrainer_NotFound() {
        // Given
        Long trainerId = 999L;
        when(trainerDao.delete(trainerId)).thenReturn(false);

        // When
        boolean result = trainerService.deleteTrainer(trainerId);

        // Then
        assertFalse(result);
        verify(trainerDao).delete(trainerId);
    }
}
