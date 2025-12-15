package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dto.request.TrainerRegistrationRequest;
import exception.GlobalExceptionHandler;
import model.Trainer;
import model.TrainingType;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private TrainerController trainerController;

    private Trainer testTrainer;
    private TrainingType fitnessType;
    private TrainingType yogaType;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(trainerController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        // Setup training types
        fitnessType = new TrainingType(1L, "Fitness");
        yogaType = new TrainingType(2L, "Yoga");

        // Setup test data
        testTrainer = new Trainer();
        testTrainer.setId(1L);
        testTrainer.setUsername("trainer.jane");
        testTrainer.setPassword("password123");
        testTrainer.setFirstName("Jane");
        testTrainer.setLastName("Smith");
        testTrainer.setSpecialization(fitnessType);
        testTrainer.setActive(true);
    }

    @Test
    @DisplayName("Register Trainer - Success")
    void register_WithValidData_ReturnsCreated() throws Exception {
        TrainerRegistrationRequest request = new TrainerRegistrationRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setSpecialization("Fitness");

        when(trainerService.createTrainer("Jane", "Smith", "Fitness", true))
                .thenReturn(testTrainer);

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("trainer.jane"))
                .andExpect(jsonPath("$.password").value("password123"));

        verify(trainerService).createTrainer("Jane", "Smith", "Fitness", true);
    }

    @Test
    @DisplayName("Register Trainer - Service throws exception")
    void register_WhenServiceThrows_ReturnsBadRequest() throws Exception {
        TrainerRegistrationRequest request = new TrainerRegistrationRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setSpecialization("Fitness");

        when(trainerService.createTrainer(any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("First name cannot be null or empty"));

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Register Trainer - Different specialization")
    void register_WithYogaSpecialization_ReturnsCreated() throws Exception {
        TrainerRegistrationRequest request = new TrainerRegistrationRequest();
        request.setFirstName("Bob");
        request.setLastName("Wilson");
        request.setSpecialization("Yoga");

        Trainer yogaTrainer = new Trainer();
        yogaTrainer.setUsername("bob.wilson");
        yogaTrainer.setPassword("xyz789");
        yogaTrainer.setSpecialization(yogaType);

        when(trainerService.createTrainer("Bob", "Wilson", "Yoga", true))
                .thenReturn(yogaTrainer);

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("bob.wilson"));

        verify(trainerService).createTrainer("Bob", "Wilson", "Yoga", true);
    }
}
