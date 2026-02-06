package com.gymcrm.controller;

import com.gymcrm.metrics.GymMetricsService;
import com.gymcrm.security.JwtTokenProvider;
import dto.request.ChangePasswordRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.TraineeService;
import service.TrainerService;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Authentication controller:
 * - POST /api/auth/login  — authenticate and return JWT Bearer token
 * - PUT  /api/auth/change-password — change user password
 * - POST /api/auth/logout — client-side token discard
 *
 * Includes in-memory brute-force protection (3 failures → 5 min block).
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication and password management endpoints")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private static final int MAX_ATTEMPTS = 3;
    private static final long BLOCK_DURATION_SECONDS = 5 * 60L;

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final JwtTokenProvider jwtTokenProvider;
    private final GymMetricsService metricsService;

    private final ConcurrentHashMap<String, LoginAttempt> attempts = new ConcurrentHashMap<>();

    public AuthController(TraineeService traineeService,
                          TrainerService trainerService,
                          JwtTokenProvider jwtTokenProvider,
                          GymMetricsService metricsService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.metricsService = metricsService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user with username and password, returns JWT token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful, JWT token returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "429", description = "Too many failed attempts, user temporarily blocked")
    })
    public ResponseEntity<?> login(@RequestBody @Valid dto.request.LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        logger.info("Login attempt for user: {}", username);

        if (isBlocked(username)) {
            logger.warn("User {} is temporarily blocked due to too many failed attempts", username);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "User temporarily blocked. Try again later."));
        }

        boolean isTrainee = traineeService.authenticateTrainee(username, password);
        boolean isTrainer = !isTrainee && trainerService.authenticateTrainer(username, password);

        if (!isTrainee && !isTrainer) {
            recordFailure(username);
            metricsService.recordAuthenticationFailure();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        // success
        resetAttempts(username);
        metricsService.recordAuthenticationSuccess();

        String role = isTrainee ? "ROLE_TRAINEE" : "ROLE_TRAINER";
        String token = jwtTokenProvider.generateToken(username, role);

        logger.info("User {} authenticated successfully with role {}", username, role);

        return ResponseEntity.ok(Map.of(
                "accessToken", token,
                "tokenType", "Bearer",
                "role", role
        ));
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change Password", description = "Change user password with old password verification")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password changed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid old password or validation error")
    })
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        logger.info("Password change request for username: {}", request.getUsername());

        // Try trainee first; if the user is not a trainee, try trainer.
        // We catch the exception from trainee auth failure so we can fall through to trainer.
        boolean changed = false;
        try {
            changed = traineeService.changePassword(
                    request.getUsername(),
                    request.getOldPassword(),
                    request.getNewPassword()
            );
        } catch (IllegalArgumentException e) {
            logger.debug("Trainee password change failed for {}, trying trainer", request.getUsername());
        }

        if (!changed) {
            try {
                changed = trainerService.changePassword(
                        request.getUsername(),
                        request.getOldPassword(),
                        request.getNewPassword()
                );
            } catch (IllegalArgumentException e) {
                logger.debug("Trainer password change also failed for {}", request.getUsername());
            }
        }

        if (!changed) {
            logger.warn("Password change failed for username: {}", request.getUsername());
            throw new IllegalArgumentException("Password change failed. Invalid credentials.");
        }

        logger.info("Password changed successfully for username: {}", request.getUsername());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Logout (client should discard the token)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logged out successfully")
    })
    public ResponseEntity<?> logout() {
        logger.info("Logout endpoint called");
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    // ==================== Brute-force protection ====================

    private boolean isBlocked(String username) {
        LoginAttempt attempt = attempts.get(username);
        if (attempt == null) {
            return false;
        }
        if (attempt.blockedUntil != null && Instant.now().isBefore(attempt.blockedUntil)) {
            return true;
        }
        return false;
    }

    private void recordFailure(String username) {
        LoginAttempt attempt = attempts.computeIfAbsent(username, k -> new LoginAttempt());
        attempt.count++;
        attempt.lastAttempt = Instant.now();
        if (attempt.count >= MAX_ATTEMPTS) {
            attempt.blockedUntil = Instant.now().plusSeconds(BLOCK_DURATION_SECONDS);
            logger.warn("User {} blocked until {}", username, attempt.blockedUntil);
        }
    }

    private void resetAttempts(String username) {
        attempts.remove(username);
    }

    private static class LoginAttempt {
        int count = 0;
        Instant lastAttempt;
        Instant blockedUntil;
    }
}
