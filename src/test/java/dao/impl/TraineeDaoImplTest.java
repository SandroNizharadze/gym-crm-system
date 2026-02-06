package dao.impl;

import jakarta.persistence.EntityManager;
import model.Trainee;
import org.hibernate.Session;
import org.hibernate.query.Query;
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

@ExtendWith(MockitoExtension.class)
public class TraineeDaoImplTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Session session;

    @Mock
    private Query<Trainee> query;

    @InjectMocks
    private TraineeDaoImpl traineeDao;

    private Trainee testTrainee;

    @BeforeEach
    void setup() {
        testTrainee = new Trainee(1L, "John", "Doe", "John.Doe", "password123", true,
                LocalDate.of(1990, 1, 1), "123 Main St");

        // Setup EntityManager mock to return Session when unwrapped
        lenient().when(entityManager.unwrap(Session.class)).thenReturn(session);
    }

    @Test
    void testCreate_Success() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        doNothing().when(session).persist(any(Trainee.class));

        // Act
        Trainee created = traineeDao.create(testTrainee);

        // Assert
        assertNotNull(created);
        assertEquals("John.Doe", created.getUsername());
        verify(session).persist(testTrainee);
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.merge(any(Trainee.class))).thenReturn(testTrainee);

        // Act
        Trainee updated = traineeDao.update(testTrainee);

        // Assert
        assertNotNull(updated);
        assertEquals(testTrainee, updated);
        verify(session).merge(testTrainee);
    }

    @Test
    void testUpdate_NullId_ThrowsException() {
        // Arrange
        Trainee traineeWithoutId = new Trainee();
        traineeWithoutId.setFirstName("John");
        traineeWithoutId.setId(null);
        when(entityManager.unwrap(Session.class)).thenReturn(session);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> traineeDao.update(traineeWithoutId));
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.get(Trainee.class, 1L)).thenReturn(testTrainee);
        doNothing().when(session).remove(testTrainee);

        // Act
        boolean result = traineeDao.delete(1L);

        // Assert
        assertTrue(result);
        verify(session).remove(testTrainee);
    }

    @Test
    void testDelete_NotFound() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.get(Trainee.class, 1L)).thenReturn(null);

        // Act
        boolean result = traineeDao.delete(1L);

        // Assert
        assertFalse(result);
        verify(session, never()).remove(any());
    }

    @Test
    void testFindById_Found() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.get(Trainee.class, 1L)).thenReturn(testTrainee);

        // Act
        Optional<Trainee> result = traineeDao.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.get(Trainee.class, 1L)).thenReturn(null);

        // Act
        Optional<Trainee> result = traineeDao.findById(1L);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testFindByUsername_Found() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.setParameter(eq("username"), anyString())).thenReturn(query);
        when(query.uniqueResultOptional()).thenReturn(Optional.of(testTrainee));

        // Act
        Optional<Trainee> result = traineeDao.findByUsername("John.Doe");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testTrainee, result.get());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testFindByUsername_NotFound() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.setParameter(eq("username"), anyString())).thenReturn(query);
        when(query.uniqueResultOptional()).thenReturn(Optional.empty());

        // Act
        Optional<Trainee> result = traineeDao.findByUsername("NonExistent");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testFindAll() {
        // Arrange
        List<Trainee> trainees = Arrays.asList(testTrainee);
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(trainees);

        // Act
        List<Trainee> result = traineeDao.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(testTrainee));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testDeleteByUsername_Success() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.setParameter(eq("username"), anyString())).thenReturn(query);
        when(query.uniqueResultOptional()).thenReturn(Optional.of(testTrainee));
        doNothing().when(session).remove(testTrainee);

        // Act
        boolean result = traineeDao.deleteByUsername("John.Doe");

        // Assert
        assertTrue(result);
        verify(session).remove(testTrainee);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testDeleteByUsername_NotFound() {
        // Arrange
        when(entityManager.unwrap(Session.class)).thenReturn(session);
        when(session.createQuery(anyString(), eq(Trainee.class))).thenReturn(query);
        when(query.setParameter(eq("username"), anyString())).thenReturn(query);
        when(query.uniqueResultOptional()).thenReturn(Optional.empty());

        // Act
        boolean result = traineeDao.deleteByUsername("NonExistent");

        // Assert
        assertFalse(result);
        verify(session, never()).remove(any());
    }
}
