package com.gymcrm.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatabaseHealthIndicatorTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private DatabaseMetaData metaData;

    private DatabaseHealthIndicator healthIndicator;

    @BeforeEach
    void setUp() {
        healthIndicator = new DatabaseHealthIndicator(dataSource);
    }

    @Test
    void health_WhenConnectionIsValid_ReturnsUp() throws SQLException {
        // Given
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(5)).thenReturn(true);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(metaData.getDatabaseProductVersion()).thenReturn("14.0");

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.UP, health.getStatus());
        assertEquals("PostgreSQL", health.getDetails().get("database"));
        assertEquals("14.0", health.getDetails().get("version"));
        assertEquals("Connection is valid", health.getDetails().get("status"));

        verify(connection).close();
    }

    @Test
    void health_WhenConnectionIsNotValid_ReturnsDown() throws SQLException {
        // Given
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(5)).thenReturn(false);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("Connection is not valid", health.getDetails().get("status"));

        verify(connection).close();
    }

    @Test
    void health_WhenSQLExceptionOccurs_ReturnsDown() throws SQLException {
        // Given
        SQLException exception = new SQLException("Connection failed");
        when(dataSource.getConnection()).thenThrow(exception);

        // When
        Health health = healthIndicator.health();

        // Then
        assertEquals(Status.DOWN, health.getStatus());
        // The error detail contains the exception message
        String errorDetail = (String) health.getDetails().get("error");
        assertNotNull(errorDetail);
        assertTrue(errorDetail.contains("Connection failed"),
                "Error detail should contain 'Connection failed', but was: " + errorDetail);
    }
}
