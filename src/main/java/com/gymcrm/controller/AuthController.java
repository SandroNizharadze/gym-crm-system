package com.gymcrm.controller;

import com.gymcrm.metrics.GymMetricsService;
import com.gymcrm.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.TraineeService;
import service.TrainerService;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple authentication controller:
 * - /api/auth/login returns JWT Bearer token
 * - /api/auth/logout just relies on client to discard the token
 * Includes a very basic in-memory brute-force protection.
 */
@RestController
@RequestMapping("/api/auth")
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
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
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

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // For simplicity we rely on the client to discard the token.
        logger.info("Logout endpoint called");
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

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

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    private static class LoginAttempt {
        int count = 0;
        Instant lastAttempt;
        Instant blockedUntil;
    }
}


