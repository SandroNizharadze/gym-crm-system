package com.gymcrm.filter;

import com.gymcrm.metrics.GymMetricsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import service.TraineeService;
import service.TrainerService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationFilterTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private GymMetricsService metricsService;

    @Mock
    private FilterChain filterChain;

    private AuthenticationFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new AuthenticationFilter(traineeService, trainerService, metricsService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void doFilter_TraineeRegistration_SkipsAuthentication() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/register");
        request.setMethod("POST");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void doFilter_TrainerRegistration_SkipsAuthentication() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainers/register");
        request.setMethod("POST");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void doFilter_ActuatorEndpoint_SkipsAuthentication() throws ServletException, IOException {
        // Given
        request.setRequestURI("/actuator/health");
        request.setMethod("GET");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void doFilter_SwaggerEndpoint_SkipsAuthentication() throws ServletException, IOException {
        // Given
        request.setRequestURI("/swagger-ui/index.html");
        request.setMethod("GET");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void doFilter_NoAuthHeader_Returns401() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(metricsService).recordAuthenticationFailure();
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_InvalidAuthHeader_Returns401() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");
        request.addHeader("Authorization", "Bearer token123");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(metricsService).recordAuthenticationFailure();
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_ValidTraineeCredentials_AllowsRequest() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");
        String credentials = Base64.getEncoder().encodeToString("john.doe:password123".getBytes(StandardCharsets.UTF_8));
        request.addHeader("Authorization", "Basic " + credentials);
        
        when(traineeService.authenticateTrainee("john.doe", "password123")).thenReturn(true);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(metricsService).recordAuthenticationSuccess();
        verify(metricsService).incrementActiveUsers();
        verify(metricsService).decrementActiveUsers();
        assertEquals("john.doe", request.getAttribute("authenticatedUsername"));
    }

    @Test
    void doFilter_ValidTrainerCredentials_AllowsRequest() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainers/jane.smith");
        request.setMethod("GET");
        String credentials = Base64.getEncoder().encodeToString("jane.smith:trainerpass".getBytes(StandardCharsets.UTF_8));
        request.addHeader("Authorization", "Basic " + credentials);
        
        when(traineeService.authenticateTrainee("jane.smith", "trainerpass")).thenReturn(false);
        when(trainerService.authenticateTrainer("jane.smith", "trainerpass")).thenReturn(true);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verify(metricsService).recordAuthenticationSuccess();
        assertEquals("jane.smith", request.getAttribute("authenticatedUsername"));
    }

    @Test
    void doFilter_InvalidCredentials_Returns401() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");
        String credentials = Base64.getEncoder().encodeToString("john.doe:wrongpassword".getBytes(StandardCharsets.UTF_8));
        request.addHeader("Authorization", "Basic " + credentials);
        
        when(traineeService.authenticateTrainee("john.doe", "wrongpassword")).thenReturn(false);
        when(trainerService.authenticateTrainer("john.doe", "wrongpassword")).thenReturn(false);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(metricsService).recordAuthenticationFailure();
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_MalformedBase64_Returns401() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");
        request.addHeader("Authorization", "Basic not-valid-base64!!!");

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(metricsService).recordAuthenticationFailure();
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_CredentialsWithoutColon_Returns401() throws ServletException, IOException {
        // Given
        request.setRequestURI("/api/trainees/john.doe");
        request.setMethod("GET");
        String credentials = Base64.getEncoder().encodeToString("usernameonly".getBytes(StandardCharsets.UTF_8));
        request.addHeader("Authorization", "Basic " + credentials);

        // When
        filter.doFilterInternal(request, response, filterChain);

        // Then
        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(metricsService).recordAuthenticationFailure();
        verifyNoInteractions(filterChain);
    }
}


