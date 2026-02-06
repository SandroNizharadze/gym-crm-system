package controller;

import dto.request.ActivationRequest;
import dto.request.TrainerRegistrationRequest;
import dto.request.UpdateTrainerRequest;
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
@RequestMapping("/api/trainers")
@Tag(name = "Trainer", description = "Trainer management endpoints")
public class TrainerController {

        private static final Logger logger = LoggerFactory.getLogger(TrainerController.class);

        private final TrainerService trainerService;
        private final TraineeService traineeService;
        private final TrainingService trainingService;

        @Autowired
        public TrainerController(TrainerService trainerService, TraineeService traineeService,
                        TrainingService trainingService) {
                this.trainerService = trainerService;
                this.traineeService = traineeService;
                this.trainingService = trainingService;
        }

        @PostMapping("/register")
        @Operation(summary = "Register Trainer", description = "Create a new trainer profile")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Trainer registered successfully"),
                        @ApiResponse(responseCode = "400", description = "Validation error")
        })
        public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody TrainerRegistrationRequest request) {
                logger.info("Registering new trainer: {} {}", request.getFirstName(), request.getLastName());

                Trainer trainer = trainerService.createTrainer(
                                request.getFirstName(),
                                request.getLastName(),
                                request.getSpecialization(),
                                true);

                RegistrationResponse response = new RegistrationResponse(trainer.getUsername(), trainer.getPassword());
                logger.info("Trainer registered successfully with username: {}", trainer.getUsername());

                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        @GetMapping("/{username}")
        @Operation(summary = "Get Trainer Profile", description = "Get trainer profile by username")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
                        @ApiResponse(responseCode = "404", description = "Trainer not found")
        })
        public ResponseEntity<TrainerProfileResponse> getProfile(@PathVariable String username) {
                logger.info("Getting profile for trainer: {}", username);

                Trainer trainer = trainerService.getTrainerByUsername(username)
                                .orElseThrow(() -> new NoSuchElementException("Trainer not found: " + username));

                TrainerProfileResponse response = mapToProfileResponse(trainer);
                return ResponseEntity.ok(response);
        }

        @PutMapping("/{username}")
        @Operation(summary = "Update Trainer Profile", description = "Update trainer profile")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
                        @ApiResponse(responseCode = "400", description = "Validation error"),
                        @ApiResponse(responseCode = "404", description = "Trainer not found")
        })
        public ResponseEntity<TrainerProfileResponse> updateProfile(
                        @PathVariable String username,
                        @Valid @RequestBody UpdateTrainerRequest request) {

                logger.info("Updating profile for trainer: {}", username);

                Trainer existingTrainer = trainerService.getTrainerByUsername(username)
                                .orElseThrow(() -> new NoSuchElementException("Trainer not found: " + username));

                Trainer updatedTrainer = trainerService.updateTrainer(
                                existingTrainer.getId(),
                                request.getFirstName(),
                                request.getLastName(),
                                existingTrainer.getSpecialization() != null
                                                ? existingTrainer.getSpecialization().getTrainingTypeName()
                                                : null, // Keep existing specialization name
                                request.getIsActive());

                TrainerProfileResponse response = mapToProfileResponse(updatedTrainer);
                logger.info("Profile updated successfully for trainer: {}", username);

                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{username}/activate")
        @Operation(summary = "Activate/Deactivate Trainer", description = "Change trainer active status")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
                        @ApiResponse(responseCode = "404", description = "Trainer not found")
        })
        public ResponseEntity<Void> updateActiveStatus(
                        @PathVariable String username,
                        @Valid @RequestBody ActivationRequest request) {

                logger.info("Updating active status for trainer: {} to {}", username, request.getIsActive());

                trainerService.setActiveStatus(username, request.getIsActive());

                logger.info("Active status updated for trainer: {}", username);
                return ResponseEntity.ok().build();
        }

        @GetMapping("/{username}/trainings")
        @Operation(summary = "Get Trainer Trainings", description = "Get trainer trainings with optional filters")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Trainings retrieved successfully"),
                        @ApiResponse(responseCode = "404", description = "Trainer not found")
        })
        public ResponseEntity<List<TrainingResponse>> getTrainings(
                        @PathVariable String username,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
                        @RequestParam(required = false) String traineeName) {

                logger.info("Getting trainings for trainer: {} with filters", username);

                // Verify trainer exists
                trainerService.getTrainerByUsername(username)
                                .orElseThrow(() -> new NoSuchElementException("Trainer not found: " + username));

                List<Training> trainings = trainingService.getTrainerTrainings(
                                username, periodFrom, periodTo, traineeName);

                List<TrainingResponse> response = trainings.stream()
                                .map(this::mapToTrainingResponse)
                                .collect(Collectors.toList());

                return ResponseEntity.ok(response);
        }

        // Helper methods for mapping
        private TrainerProfileResponse mapToProfileResponse(Trainer trainer) {
                // Use the trainer's own ManyToMany relationship to get assigned trainees
                List<TraineeSummaryResponse> trainees = trainer.getTrainees() != null
                                ? trainer.getTrainees().stream()
                                                .map(this::mapToTraineeSummary)
                                                .collect(Collectors.toList())
                                : List.of();

                return new TrainerProfileResponse(
                                trainer.getUsername(),
                                trainer.getFirstName(),
                                trainer.getLastName(),
                                trainer.getSpecialization() != null
                                                ? trainer.getSpecialization().getTrainingTypeName()
                                                : null,
                                trainer.isActive(),
                                trainees);
        }

        private TraineeSummaryResponse mapToTraineeSummary(Trainee trainee) {
                return new TraineeSummaryResponse(
                                trainee.getUsername(),
                                trainee.getFirstName(),
                                trainee.getLastName());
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
                                training.getTrainingType() != null ? training.getTrainingType().getTrainingTypeName()
                                                : null,
                                trainerName,
                                traineeName,
                                training.getTrainingDuration());
        }
}
