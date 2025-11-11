package dao.impl;

import model.Trainee;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import storage.Storage;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TraineeDaoImplTest {

    @Mock
    private Storage storage;

    @InjectMocks
    private TraineeDaoImpl traineeDao;

    private Trainee testTrainee;

    @BeforeEach
    void setup() {
        User testUser = new User("John", "Doe", "John.Doe",
                "password123", true);
        testTrainee = new Trainee(1L, "John", "Doe", "John.Doe", "password123", true,
                LocalDate.of(1990, 1, 1), "123 Main St");
    }

    @Test
    void testCreate_Success() {
        // Arrange
        doAnswer(invocation -> {
            Trainee trainee = invocation.getArgument(0);
            trainee.setId(1L); // Simulate ID generation
            return null;
        }).when(storage).saveTrainee(any(Trainee.class));

        // Act
        Trainee created = traineeDao.create(testTrainee);

        // Assert
        assertNotNull(created);
        assertEquals(1L, created.getId());
        verify(storage, times(1)).saveTrainee(testTrainee);

    }

    @Test
    void testUpdate_Success() {
        // Arrange
        Map<Long, Trainee> traineeMap = new HashMap<>();
        traineeMap.put(1L, testTrainee);
        when(storage.getTraineeStorage()).thenReturn(traineeMap);

        // Act
        Trainee updated = traineeDao.update(testTrainee);

        // Assert
        assertNotNull(updated);
        assertEquals(testTrainee, updated);
        verify(storage, times(1)).saveTrainee(testTrainee);
    }

    @Test
    void testUpdate_NotFound_ThrowsException() {
        // Arrange
        when(storage.getTraineeStorage()).thenReturn(new HashMap<>());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> traineeDao.update(testTrainee));
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(storage.getTrainee(1L)).thenReturn(testTrainee);

        // Act
        boolean result = traineeDao.delete(1L);

        // Assert
        assertTrue(result);
        verify(storage, times(1)).deleteTrainee(1L);
    }

    @Test
    void testDelete_NotFound() {
        // Arrange
        when(storage.getTrainee(1L)).thenReturn(null);

        // Act
        boolean result = traineeDao.delete(1L);

        // Assert
        assertFalse(result);
        verify(storage, never()).deleteTrainee(1L);
    }

    @Test
    void testFindById_Found() {
        // Arrange
        when(storage.getTrainee(1L)).thenReturn(testTrainee);

        // Act
        Optional<Trainee> result = traineeDao.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(storage.getTrainee(1L)).thenReturn(null);

        // Act
        Optional<Trainee> result = traineeDao.findById(1L);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testFindByUsername_Found() {
        // Arrange
        Map<Long, Trainee> traineeMap = new HashMap<>();
        traineeMap.put(1L, testTrainee);
        when(storage.getTraineeStorage()).thenReturn(traineeMap);

        // Act
        Optional<Trainee> result = traineeDao.findByUsername("John.Doe");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
    }

    @Test
    void testFindByUsername_NotFound() {
        // Arrange
        Map<Long, Trainee> traineeMap = new HashMap<>();
        when(storage.getTraineeStorage()).thenReturn(traineeMap);

        // Act
        Optional<Trainee> result = traineeDao.findByUsername("NonExistent");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void testFindAll() {
        // Arrange
        Map<Long, Trainee> traineeMap = new HashMap<>();
        traineeMap.put(1L, testTrainee);
        when(storage.getTraineeStorage()).thenReturn(traineeMap);

        // Act
        List<Trainee> result = traineeDao.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(testTrainee));
    }

}
