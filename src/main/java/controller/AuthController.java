package controller;

import dto.request.ChangePasswordRequest;
import dto.request.LoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.TraineeService;
import service.TrainerService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication and password management endpoints")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @Autowired
    public AuthController(TraineeService traineeService, TrainerService trainerService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
    }

    @GetMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user with username and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Login attempt for username: {}", request.getUsername());

        boolean authenticated = traineeService.authenticateTrainee(request.getUsername(), request.getPassword()) ||
                trainerService.authenticateTrainer(request.getUsername(), request.getPassword());

        if (!authenticated) {
            logger.warn("Login failed for username: {}", request.getUsername());
            throw new SecurityException("Invalid username or password");
        }

        logger.info("Login successful for username: {}", request.getUsername());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change Password", description = "Change user password with old password verification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password changed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid old password or validation error")
    })
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        logger.info("Password change request for username: {}", request.getUsername());

        boolean changed = traineeService.changePassword(
                request.getUsername(),
                request.getOldPassword(),
                request.getNewPassword()
        );

        if (!changed) {
            changed = trainerService.changePassword(
                    request.getUsername(),
                    request.getOldPassword(),
                    request.getNewPassword()
            );
        }

        if (!changed) {
            logger.warn("Password change failed for username: {}", request.getUsername());
            throw new IllegalArgumentException("Password change failed. Invalid credentials.");
        }

        logger.info("Password changed successfully for username: {}", request.getUsername());
        return ResponseEntity.ok().build();
    }
}

