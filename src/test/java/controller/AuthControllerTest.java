package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gymcrm.controller.AuthController;
import com.gymcrm.metrics.GymMetricsService;
import com.gymcrm.security.JwtTokenProvider;
import dto.request.ChangePasswordRequest;
import dto.request.LoginRequest;
import exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import service.TraineeService;
import service.TrainerService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private GymMetricsService metricsService;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        authController = new AuthController(traineeService, trainerService, jwtTokenProvider, metricsService);

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    @DisplayName("Login - Success with trainee credentials")
    void login_WithValidTraineeCredentials_ReturnsOk() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("john.doe");
        request.setPassword("password123");

        when(traineeService.authenticateTrainee("john.doe", "password123")).thenReturn(true);
        when(jwtTokenProvider.generateToken("john.doe", "ROLE_TRAINEE")).thenReturn("mock-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(traineeService).authenticateTrainee("john.doe", "password123");
    }

    @Test
    @DisplayName("Login - Success with trainer credentials")
    void login_WithValidTrainerCredentials_ReturnsOk() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("trainer.jane");
        request.setPassword("password456");

        when(traineeService.authenticateTrainee("trainer.jane", "password456")).thenReturn(false);
        when(trainerService.authenticateTrainer("trainer.jane", "password456")).thenReturn(true);
        when(jwtTokenProvider.generateToken("trainer.jane", "ROLE_TRAINER")).thenReturn("mock-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mock-jwt-token"));

        verify(trainerService).authenticateTrainer("trainer.jane", "password456");
    }

    @Test
    @DisplayName("Login - Failure with invalid credentials")
    void login_WithInvalidCredentials_ReturnsUnauthorized() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("invalid.user");
        request.setPassword("wrongpass");

        when(traineeService.authenticateTrainee("invalid.user", "wrongpass")).thenReturn(false);
        when(trainerService.authenticateTrainer("invalid.user", "wrongpass")).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Change Password - Success for trainee")
    void changePassword_ForTrainee_ReturnsOk() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("john.doe");
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass");

        when(traineeService.changePassword("john.doe", "oldpass", "newpass")).thenReturn(true);

        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(traineeService).changePassword("john.doe", "oldpass", "newpass");
    }

    @Test
    @DisplayName("Change Password - Success for trainer (trainee auth throws, falls through)")
    void changePassword_ForTrainer_ReturnsOk() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("trainer.jane");
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass");

        when(traineeService.changePassword("trainer.jane", "oldpass", "newpass"))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));
        when(trainerService.changePassword("trainer.jane", "oldpass", "newpass")).thenReturn(true);

        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(trainerService).changePassword("trainer.jane", "oldpass", "newpass");
    }

    @Test
    @DisplayName("Change Password - Failure with invalid old password")
    void changePassword_WithInvalidOldPassword_ReturnsBadRequest() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("john.doe");
        request.setOldPassword("wrongpass");
        request.setNewPassword("newpass");

        when(traineeService.changePassword("john.doe", "wrongpass", "newpass"))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));
        when(trainerService.changePassword("john.doe", "wrongpass", "newpass"))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Change Password - Validation error with missing fields")
    void changePassword_WithMissingFields_ReturnsBadRequest() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUsername("john.doe");
        // Missing oldPassword and newPassword

        mockMvc.perform(put("/api/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
