package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dto.request.TraineeRegistrationRequest;
import exception.GlobalExceptionHandler;
import model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import service.TraineeService;
import service.TrainerService;
import service.TrainingService;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private TraineeController traineeController;

    private Trainee testTrainee;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        // Setup test data
        testTrainee = new Trainee();
        testTrainee.setId(1L);
        testTrainee.setUsername("john.doe");
        testTrainee.setPassword("password123");
        testTrainee.setFirstName("John");
        testTrainee.setLastName("Doe");
        testTrainee.setDateOfBirth(LocalDate.of(1990, 1, 15));
        testTrainee.setAddress("123 Main St");
        testTrainee.setActive(true);
    }

    @Test
    @DisplayName("Register Trainee - Success")
    void register_WithValidData_ReturnsCreated() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setDateOfBirth(LocalDate.of(1990, 1, 15));
        request.setAddress("123 Main St");

        when(traineeService.createTrainee(eq("John"), eq("Doe"), any(), eq("123 Main St"), eq(true)))
                .thenReturn(testTrainee);

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("john.doe"))
                .andExpect(jsonPath("$.password").value("password123"));

        verify(traineeService).createTrainee(eq("John"), eq("Doe"), any(), eq("123 Main St"), eq(true));
    }

    @Test
    @DisplayName("Register Trainee - Without optional fields")
    void register_WithoutOptionalFields_ReturnsCreated() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");

        Trainee createdTrainee = new Trainee();
        createdTrainee.setUsername("jane.smith");
        createdTrainee.setPassword("abc123");

        when(traineeService.createTrainee(eq("Jane"), eq("Smith"), isNull(), isNull(), eq(true)))
                .thenReturn(createdTrainee);

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("jane.smith"));

        verify(traineeService).createTrainee("Jane", "Smith", null, null, true);
    }

    @Test
    @DisplayName("Register Trainee - Service throws exception")
    void register_WhenServiceThrows_ReturnsBadRequest() throws Exception {
        TraineeRegistrationRequest request = new TraineeRegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");

        when(traineeService.createTrainee(any(), any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("FirstName cannot be null or empty"));

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

}
