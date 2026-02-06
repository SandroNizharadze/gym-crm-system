package controller;

import dto.request.ActivationRequest;
import dto.request.TraineeRegistrationRequest;
import dto.request.UpdateTraineeRequest;
import dto.request.UpdateTrainersListRequest;
import dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import model.Trainee;
import model.Trainer;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.TraineeService;
import service.TrainerService;
import service.TrainingService;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trainees")
@Tag(name = "Trainee", description = "Trainee management endpoints")
public class TraineeController {

    private static final Logger logger = LoggerFactory.getLogger(TraineeController.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TraineeController(TraineeService traineeService, TrainerService trainerService,
                             TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register Trainee", description = "Create a new trainee profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trainee registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody TraineeRegistrationRequest request) {
        logger.info("Registering new trainee: {} {}", request.getFirstName(), request.getLastName());

        Trainee trainee = traineeService.createTrainee(
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getAddress(),
                true
        );

        RegistrationResponse response = new RegistrationResponse(trainee.getUsername(), trainee.getPassword());
        logger.info("Trainee registered successfully with username: {}", trainee.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get Trainee Profile", description = "Get trainee profile by username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<TraineeProfileResponse> getProfile(@PathVariable String username) {
        logger.info("Getting profile for trainee: {}", username);

        Trainee trainee = traineeService.getTraineeByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found: " + username));

        TraineeProfileResponse response = mapToProfileResponse(trainee);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update Trainee Profile", description = "Update trainee profile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<TraineeProfileResponse> updateProfile(
            @PathVariable String username,
            @Valid @RequestBody UpdateTraineeRequest request) {

        logger.info("Updating profile for trainee: {}", username);

        Trainee existingTrainee = traineeService.getTraineeByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found: " + username));

        Trainee updatedTrainee = traineeService.updateTrainee(
                existingTrainee.getId(),
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getAddress(),
                request.getIsActive()
        );

        TraineeProfileResponse response = mapToProfileResponse(updatedTrainee);
        logger.info("Profile updated successfully for trainee: {}", username);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete Trainee Profile", description = "Delete trainee profile and associated trainings")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<Void> deleteProfile(@PathVariable String username) {
        logger.info("Deleting profile for trainee: {}", username);

        boolean deleted = traineeService.deleteTraineeByUsername(username);
        if (!deleted) {
            throw new NoSuchElementException("Trainee not found: " + username);
        }

        logger.info("Profile deleted successfully for trainee: {}", username);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{username}/activate")
    @Operation(summary = "Activate/Deactivate Trainee", description = "Change trainee active status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<Void> updateActiveStatus(
            @PathVariable String username,
            @Valid @RequestBody ActivationRequest request) {

        logger.info("Updating active status for trainee: {} to {}", username, request.getIsActive());

        traineeService.setActiveStatus(username, request.getIsActive());

        logger.info("Active status updated for trainee: {}", username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get Trainee Trainings", description = "Get trainee trainings with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainings retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<List<TrainingResponse>> getTrainings(
            @PathVariable String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(required = false) String trainerName,
            @RequestParam(required = false) String trainingType) {

        logger.info("Getting trainings for trainee: {} with filters", username);

        // Verify trainee exists
        traineeService.getTraineeByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found: " + username));

        List<Training> trainings = trainingService.getTraineeTrainings(
                username, periodFrom, periodTo, trainerName, trainingType);

        List<TrainingResponse> response = trainings.stream()
                .map(this::mapToTrainingResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{username}/not-assigned-trainers")
    @Operation(summary = "Get Not Assigned Trainers", description = "Get active trainers not assigned to trainee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainers retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<List<TrainerSummaryResponse>> getNotAssignedTrainers(@PathVariable String username) {
        logger.info("Getting not assigned trainers for trainee: {}", username);

        // Verify trainee exists
        traineeService.getTraineeByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found: " + username));

        List<Trainer> trainers = traineeService.getUnassignedTrainers(username);

        List<TrainerSummaryResponse> response = trainers.stream()
                .map(this::mapToTrainerSummary)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update Trainee's Trainers", description = "Update list of trainers assigned to trainee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainers updated successfully"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<List<TrainerSummaryResponse>> updateTrainers(
            @PathVariable String username,
            @Valid @RequestBody UpdateTrainersListRequest request) {

        logger.info("Updating trainers for trainee: {}", username);

        List<Trainer> updatedTrainers = traineeService.updateTrainersList(username, request.getTrainerUsernames());

        List<TrainerSummaryResponse> response = updatedTrainers.stream()
                .map(this::mapToTrainerSummary)
                .collect(Collectors.toList());

        logger.info("Trainers updated successfully for trainee: {}", username);
        return ResponseEntity.ok(response);
    }

    // Helper methods for mapping
    private TraineeProfileResponse mapToProfileResponse(Trainee trainee) {
        // Use the trainee's own ManyToMany relationship to get assigned trainers
        List<TrainerSummaryResponse> trainers = trainee.getTrainers() != null
                ? trainee.getTrainers().stream()
                        .map(this::mapToTrainerSummary)
                        .collect(Collectors.toList())
                : List.of();

        return new TraineeProfileResponse(
                trainee.getUsername(),
                trainee.getFirstName(),
                trainee.getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.isActive(),
                trainers
        );
    }

    private TrainerSummaryResponse mapToTrainerSummary(Trainer trainer) {
        return new TrainerSummaryResponse(
                trainer.getUsername(),
                trainer.getFirstName(),
                trainer.getLastName(),
                trainer.getSpecialization() != null ? trainer.getSpecialization().getTrainingTypeName() : null
        );
    }

    private TrainingResponse mapToTrainingResponse(Training training) {
        String trainerName = null;
        String traineeName = null;

        if (training.getTrainerId() != null) {
            trainerName = trainerService.getTrainerById(training.getTrainerId())
                    .map(t -> t.getFirstName() + " " + t.getLastName())
                    .orElse(null);
        }

        if (training.getTraineeId() != null) {
            traineeName = traineeService.getTraineeById(training.getTraineeId())
                    .map(t -> t.getFirstName() + " " + t.getLastName())
                    .orElse(null);
        }

        return new TrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType() != null ? training.getTrainingType().getTrainingTypeName() : null,
                trainerName,
                traineeName,
                training.getTrainingDuration()
        );
    }
}

