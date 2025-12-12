package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dto.request.TrainingRequest;
import exception.GlobalExceptionHandler;
import model.Training;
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
import service.TrainingService;
import service.TrainingTypeService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainingTypeService trainingTypeService;

    @InjectMocks
    private TrainingController trainingController;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(trainingController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    @DisplayName("Add Training - Success")
    void addTraining_WithValidData_ReturnsOk() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("john.doe");
        request.setTrainerUsername("trainer.jane");
        request.setTrainingName("Morning Workout");
        request.setTrainingDate(LocalDate.now().plusDays(1));
        request.setTrainingDuration(60);

        Training training = new Training();
        training.setId(1L);
        training.setTrainingName("Morning Workout");

        when(trainingService.createTrainingByUsernames(
                eq("john.doe"), eq("trainer.jane"), eq("Morning Workout"), any(), eq(60)))
                .thenReturn(training);

        mockMvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(trainingService).createTrainingByUsernames(
                "john.doe", "trainer.jane", "Morning Workout", request.getTrainingDate(), 60);
    }

    @Test
    @DisplayName("Add Training - Validation error with missing trainee username")
    void addTraining_WithMissingTraineeUsername_ReturnsBadRequest() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTrainerUsername("trainer.jane");
        request.setTrainingName("Morning Workout");
        request.setTrainingDate(LocalDate.now().plusDays(1));
        request.setTrainingDuration(60);

        mockMvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Add Training - Validation error with missing trainer username")
    void addTraining_WithMissingTrainerUsername_ReturnsBadRequest() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("john.doe");
        request.setTrainingName("Morning Workout");
        request.setTrainingDate(LocalDate.now().plusDays(1));
        request.setTrainingDuration(60);

        mockMvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Add Training - Validation error with negative duration")
    void addTraining_WithNegativeDuration_ReturnsBadRequest() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("john.doe");
        request.setTrainerUsername("trainer.jane");
        request.setTrainingName("Morning Workout");
        request.setTrainingDate(LocalDate.now().plusDays(1));
        request.setTrainingDuration(-30);

        mockMvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Add Training - Trainee not found")
    void addTraining_WithNonExistingTrainee_ReturnsBadRequest() throws Exception {
        TrainingRequest request = new TrainingRequest();
        request.setTraineeUsername("unknown");
        request.setTrainerUsername("trainer.jane");
        request.setTrainingName("Morning Workout");
        request.setTrainingDate(LocalDate.now().plusDays(1));
        request.setTrainingDuration(60);

        when(trainingService.createTrainingByUsernames(
                eq("unknown"), eq("trainer.jane"), eq("Morning Workout"), any(), eq(60)))
                .thenThrow(new IllegalArgumentException("Trainee not found: unknown"));

        mockMvc.perform(post("/api/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Get Training Types - Success")
    void getTrainingTypes_ReturnsAllTypes() throws Exception {
        TrainingType fitness = new TrainingType();
        fitness.setId(1L);
        fitness.setTrainingTypeName("Fitness");

        TrainingType yoga = new TrainingType();
        yoga.setId(2L);
        yoga.setTrainingTypeName("Yoga");

        TrainingType cardio = new TrainingType();
        cardio.setId(3L);
        cardio.setTrainingTypeName("Cardio");

        when(trainingTypeService.getAllTrainingTypes())
                .thenReturn(List.of(fitness, yoga, cardio));

        mockMvc.perform(get("/api/trainings/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].trainingType").value("Fitness"))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].trainingType").value("Yoga"))
                .andExpect(jsonPath("$[2].trainingType").value("Cardio"));
    }

    @Test
    @DisplayName("Get Training Types - Empty list")
    void getTrainingTypes_WhenEmpty_ReturnsEmptyArray() throws Exception {
        when(trainingTypeService.getAllTrainingTypes()).thenReturn(List.of());

        mockMvc.perform(get("/api/trainings/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}

