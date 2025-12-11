package controller;

import dto.request.TrainingRequest;
import dto.response.TrainingTypeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.TrainingService;
import service.TrainingTypeService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trainings")
@Tag(name = "Training", description = "Training management endpoints")
public class TrainingController {

    private static final Logger logger = LoggerFactory.getLogger(TrainingController.class);

    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    @Autowired
    public TrainingController(TrainingService trainingService, TrainingTypeService trainingTypeService) {
        this.trainingService = trainingService;
        this.trainingTypeService = trainingTypeService;
    }

    @PostMapping
    @Operation(summary = "Add Training", description = "Create a new training session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error or invalid trainee/trainer")
    })
    public ResponseEntity<Void> addTraining(@Valid @RequestBody TrainingRequest request) {
        logger.info("Adding new training: {} for trainee: {} with trainer: {}",
                request.getTrainingName(), request.getTraineeUsername(), request.getTrainerUsername());

        trainingService.createTrainingByUsernames(
                request.getTraineeUsername(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingDate(),
                request.getTrainingDuration()
        );

        logger.info("Training created successfully");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/types")
    @Operation(summary = "Get Training Types", description = "Get all available training types")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training types retrieved successfully")
    })
    public ResponseEntity<List<TrainingTypeResponse>> getTrainingTypes() {
        logger.info("Getting all training types");

        List<TrainingType> trainingTypes = trainingTypeService.getAllTrainingTypes();

        List<TrainingTypeResponse> response = trainingTypes.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private TrainingTypeResponse mapToResponse(TrainingType trainingType) {
        return new TrainingTypeResponse(
                trainingType.getId(),
                trainingType.getTrainingTypeName()
        );
    }
}

