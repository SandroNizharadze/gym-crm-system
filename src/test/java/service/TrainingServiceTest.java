package service;

import dao.TraineeDao;
import dao.TrainerDao;
import dao.TrainingDao;
import model.Trainee;
import model.Trainer;
import model.Training;
import model.TrainingType;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TrainingService
 * Tests training session creation and retrieval operations
 */
@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingDao trainingDao;

    @Mock
    private TraineeDao traineeDao;

    @Mock
    private TrainerDao trainerDao;

    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private TrainingService trainingService;

    private Trainee testTrainee;
    private Trainer testTrainer;
    private Training testTraining;
    private TrainingType yogaType;
    private TrainingType cardioType;

    @BeforeEach
    void setUp() {
        User traineeUser = new User("John", "Doe", "John.Doe", "Pass123", true);
        User trainerUser = new User("Jane", "Smith", "Jane.Smith", "Pass456", true);

        testTrainee = new Trainee(1L, "John", "Doe", "John.Doe", "Pass123", true,
                LocalDate.of(1990, 5, 15), "123 Main St");
        yogaType = new TrainingType(1L, "Yoga");
        testTrainer = new Trainer(1L, "Jane", "Smith", "Jane.Smith", "Pass456", true, yogaType);

        // Setup training types
        cardioType = new TrainingType(2L, "Cardio");

        testTraining = new Training(testTrainee, testTrainer, "Morning Session",
                yogaType, LocalDate.now(), 60);
        testTraining.setId(1L);
    }

    @Test
    void testCreateTraining_Success() {
        // Given
        Long traineeId = 1L;
        Long trainerId = 1L;
        String trainingName = "Morning Session";
        String trainingType = "Yoga";
        LocalDate trainingDate = LocalDate.now();
        Integer duration = 60;

        when(traineeDao.findById(traineeId)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(trainerId)).thenReturn(Optional.of(testTrainer));
        when(trainingTypeService.getTrainingTypeByName(trainingType)).thenReturn(Optional.of(yogaType));
        when(trainingDao.create(any(Training.class))).thenReturn(testTraining);

        // When
        Training result = trainingService.createTraining(traineeId, trainerId, trainingName,
                trainingType, trainingDate, duration);

        // Then
        assertNotNull(result);
        assertEquals(testTraining.getId(), result.getId());
        assertEquals(trainingName, result.getTrainingName());
        assertEquals(trainingType, result.getTrainingType().getTrainingTypeName());
        assertEquals(duration, result.getTrainingDuration());

        verify(traineeDao).findById(traineeId);
        verify(trainerDao).findById(trainerId);
        verify(trainingDao).create(argThat(training -> training.getTraineeId().equals(traineeId) &&
                training.getTrainerId().equals(trainerId) &&
                training.getTrainingName().equals(trainingName) &&
                training.getTrainingType().getTrainingTypeName().equals(trainingType) &&
                training.getTrainingDate().equals(trainingDate) &&
                training.getTrainingDuration().equals(duration)));
    }

    @Test
    void testCreateTraining_TraineeNotFound_ThrowsException() {
        // Given
        Long traineeId = 999L;
        Long trainerId = 1L;

        when(traineeDao.findById(traineeId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.createTraining(traineeId, trainerId, "Session",
                        "Yoga", LocalDate.now(), 60));

        assertEquals("Trainee not found with ID: 999", exception.getMessage());
        verify(traineeDao).findById(traineeId);
        verify(trainerDao, never()).findById(anyLong());
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void testCreateTraining_TrainerNotFound_ThrowsException() {
        // Given
        Long traineeId = 1L;
        Long trainerId = 999L;

        when(traineeDao.findById(traineeId)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(trainerId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trainingService.createTraining(traineeId, trainerId, "Session",
                        "Yoga", LocalDate.now(), 60));

        assertEquals("Trainer not found with ID: 999", exception.getMessage());
        verify(traineeDao).findById(traineeId);
        verify(trainerDao).findById(trainerId);
        verify(trainingDao, never()).create(any(Training.class));
    }

    @Test
    void testCreateTraining_WithDifferentDuration() {
        // Given
        when(traineeDao.findById(1L)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(1L)).thenReturn(Optional.of(testTrainer));
        when(trainingTypeService.getTrainingTypeByName("Yoga")).thenReturn(Optional.of(yogaType));

        Training training90min = new Training(2L, 1L, 1L, "Extended Session",
                yogaType, LocalDate.now(), 90);
        when(trainingDao.create(any(Training.class))).thenReturn(training90min);

        // When
        Training result = trainingService.createTraining(1L, 1L, "Extended Session",
                "Yoga", LocalDate.now(), 90);

        // Then
        assertNotNull(result);
        assertEquals(90, result.getTrainingDuration());
    }

    @Test
    void testCreateTraining_WithDifferentType() {
        // Given
        when(traineeDao.findById(1L)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(1L)).thenReturn(Optional.of(testTrainer));
        when(trainingTypeService.getTrainingTypeByName("Cardio")).thenReturn(Optional.of(cardioType));

        Training cardioTraining = new Training(3L, 1L, 1L, "Cardio Blast",
                cardioType, LocalDate.now(), 45);
        when(trainingDao.create(any(Training.class))).thenReturn(cardioTraining);

        // When
        Training result = trainingService.createTraining(1L, 1L, "Cardio Blast",
                "Cardio", LocalDate.now(), 45);

        // Then
        assertNotNull(result);
        assertEquals("Cardio", result.getTrainingType().getTrainingTypeName());
        assertEquals("Cardio Blast", result.getTrainingName());
    }

    @Test
    void testGetTrainingById_Found() {
        // Given
        Long trainingId = 1L;
        when(trainingDao.findById(trainingId)).thenReturn(Optional.of(testTraining));

        // When
        Optional<Training> result = trainingService.getTrainingById(trainingId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTraining, result.get());
        verify(trainingDao).findById(trainingId);
    }

    @Test
    void testGetTrainingById_NotFound() {
        // Given
        Long trainingId = 999L;
        when(trainingDao.findById(trainingId)).thenReturn(Optional.empty());

        // When
        Optional<Training> result = trainingService.getTrainingById(trainingId);

        // Then
        assertFalse(result.isPresent());
        verify(trainingDao).findById(trainingId);
    }

    @Test
    void testGetAllTrainings() {
        // Given
        Training training2 = new Training(2L, 1L, 1L, "Evening Session",
                cardioType, LocalDate.now().plusDays(1), 45);
        List<Training> trainings = Arrays.asList(testTraining, training2);

        when(trainingDao.findAll()).thenReturn(trainings);

        // When
        List<Training> result = trainingService.getAllTrainings();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(testTraining));
        assertTrue(result.contains(training2));
        verify(trainingDao).findAll();
    }

    @Test
    void testGetAllTrainings_EmptyList() {
        // Given
        when(trainingDao.findAll()).thenReturn(Arrays.asList());

        // When
        List<Training> result = trainingService.getAllTrainings();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingDao).findAll();
    }

    @Test
    void testGetTrainingsByTraineeId() {
        // Given
        Long traineeId = 1L;
        Training training2 = new Training(2L, traineeId, 2L, "Afternoon Yoga",
                yogaType, LocalDate.now().plusDays(1), 60);
        List<Training> traineeTrainings = Arrays.asList(testTraining, training2);

        when(trainingDao.findByTraineeId(traineeId)).thenReturn(traineeTrainings);

        // When
        List<Training> result = trainingService.getTrainingsByTraineeId(traineeId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getTraineeId().equals(traineeId)));
        verify(trainingDao).findByTraineeId(traineeId);
    }

    @Test
    void testGetTrainingsByTraineeId_NoTrainings() {
        // Given
        Long traineeId = 999L;
        when(trainingDao.findByTraineeId(traineeId)).thenReturn(Arrays.asList());

        // When
        List<Training> result = trainingService.getTrainingsByTraineeId(traineeId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingDao).findByTraineeId(traineeId);
    }

    @Test
    void testGetTrainingsByTrainerId() {
        // Given
        Long trainerId = 1L;
        Training training2 = new Training(2L, 2L, trainerId, "Group Yoga",
                yogaType, LocalDate.now().plusDays(2), 90);
        List<Training> trainerTrainings = Arrays.asList(testTraining, training2);

        when(trainingDao.findByTrainerId(trainerId)).thenReturn(trainerTrainings);

        // When
        List<Training> result = trainingService.getTrainingsByTrainerId(trainerId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getTrainerId().equals(trainerId)));
        verify(trainingDao).findByTrainerId(trainerId);
    }

    @Test
    void testGetTrainingsByTrainerId_NoTrainings() {
        // Given
        Long trainerId = 999L;
        when(trainingDao.findByTrainerId(trainerId)).thenReturn(Arrays.asList());

        // When
        List<Training> result = trainingService.getTrainingsByTrainerId(trainerId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingDao).findByTrainerId(trainerId);
    }

    @Test
    void testCreateTraining_FutureDate() {
        // Given
        LocalDate futureDate = LocalDate.now().plusDays(7);
        when(traineeDao.findById(1L)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(1L)).thenReturn(Optional.of(testTrainer));
        when(trainingTypeService.getTrainingTypeByName("Yoga")).thenReturn(Optional.of(yogaType));

        Training futureTraining = new Training(4L, 1L, 1L, "Future Session",
                yogaType, futureDate, 60);
        when(trainingDao.create(any(Training.class))).thenReturn(futureTraining);

        // When
        Training result = trainingService.createTraining(1L, 1L, "Future Session",
                "Yoga", futureDate, 60);

        // Then
        assertNotNull(result);
        assertEquals(futureDate, result.getTrainingDate());
    }

    @Test
    void testCreateTraining_MultipleDifferentTypes() {
        // Given
        when(traineeDao.findById(1L)).thenReturn(Optional.of(testTrainee));
        when(trainerDao.findById(1L)).thenReturn(Optional.of(testTrainer));

        String[] trainingTypes = { "Yoga", "Cardio", "Strength Training", "Pilates" };

        for (String type : trainingTypes) {
            TrainingType trainingType = new TrainingType(null, type);
            when(trainingTypeService.getTrainingTypeByName(type)).thenReturn(Optional.of(trainingType));

            Training training = new Training(null, 1L, 1L, type + " Session",
                    trainingType, LocalDate.now(), 60);
            when(trainingDao.create(any(Training.class)))
                    .thenReturn(training);

            // When
            Training result = trainingService.createTraining(1L, 1L, type + " Session",
                    type, LocalDate.now(), 60);

            // Then
            assertNotNull(result);
            assertEquals(type, result.getTrainingType().getTrainingTypeName());
        }
    }

    @Test
    void testGetTraineeTrainings_WithAllFilters() {
        // Given
        String traineeUsername = "John.Doe";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 12, 31);
        String trainerName = "Jane";
        String trainingTypeName = "Yoga";

        List<Training> expectedTrainings = Arrays.asList(testTraining);
        when(trainingDao.findTraineeTrainingsWithCriteria(traineeUsername, fromDate, toDate,
                trainerName, trainingTypeName)).thenReturn(expectedTrainings);

        // When
        List<Training> result = trainingService.getTraineeTrainings(traineeUsername, fromDate,
                toDate, trainerName, trainingTypeName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trainingDao).findTraineeTrainingsWithCriteria(traineeUsername, fromDate, toDate,
                trainerName, trainingTypeName);
    }

    @Test
    void testGetTraineeTrainings_WithNoFilters() {
        // Given
        String traineeUsername = "John.Doe";
        List<Training> expectedTrainings = Arrays.asList(testTraining);
        when(trainingDao.findTraineeTrainingsWithCriteria(traineeUsername, null, null,
                null, null)).thenReturn(expectedTrainings);

        // When
        List<Training> result = trainingService.getTraineeTrainings(traineeUsername, null,
                null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trainingDao).findTraineeTrainingsWithCriteria(traineeUsername, null, null,
                null, null);
    }

    @Test
    void testGetTrainerTrainings_WithAllFilters() {
        // Given
        String trainerUsername = "Jane.Doe";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 12, 31);
        String traineeName = "John";

        List<Training> expectedTrainings = Arrays.asList(testTraining);
        when(trainingDao.findTrainerTrainingsWithCriteria(trainerUsername, fromDate, toDate,
                traineeName)).thenReturn(expectedTrainings);

        // When
        List<Training> result = trainingService.getTrainerTrainings(trainerUsername, fromDate,
                toDate, traineeName);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trainingDao).findTrainerTrainingsWithCriteria(trainerUsername, fromDate, toDate,
                traineeName);
    }

    @Test
    void testGetTrainerTrainings_WithNoFilters() {
        // Given
        String trainerUsername = "Jane.Doe";
        List<Training> expectedTrainings = Arrays.asList(testTraining);
        when(trainingDao.findTrainerTrainingsWithCriteria(trainerUsername, null, null,
                null)).thenReturn(expectedTrainings);

        // When
        List<Training> result = trainingService.getTrainerTrainings(trainerUsername, null,
                null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trainingDao).findTrainerTrainingsWithCriteria(trainerUsername, null, null, null);
    }
}
