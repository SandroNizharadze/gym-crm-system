package com.gymcrm.filter;

import com.gymcrm.metrics.GymMetricsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import service.TraineeService;
import service.TrainerService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;

/**
 * Authentication filter for API endpoints.
 * Validates Basic authentication credentials against trainee and trainer
 * services.
 * Skips authentication for registration endpoints and actuator endpoints.
 */
public class AuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/trainees/register",
            "/api/trainers/register");

    private static final Set<String> EXCLUDED_PATH_PREFIXES = Set.of(
            "/actuator",
            "/swagger-ui",
            "/api-docs",
            "/v3/api-docs");

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final GymMetricsService metricsService;

    public AuthenticationFilter(TraineeService traineeService,
            TrainerService trainerService,
            GymMetricsService metricsService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.metricsService = metricsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        logger.debug("Processing request: {} {}", method, path);

        // Skip authentication for public registration endpoints (POST only)
        if (isPublicPath(path, method)) {
            logger.debug("Public path, skipping authentication: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // Skip authentication for excluded paths (actuator, swagger, etc.)
        if (isExcludedPath(path)) {
            logger.debug("Excluded path, skipping authentication: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // Get Authorization header
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            logger.warn("Missing or invalid Authorization header for request: {}", path);
            if (metricsService != null) {
                metricsService.recordAuthenticationFailure();
            }
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        try {
            // Decode Base64 credentials
            String base64Credentials = authHeader.substring("Basic ".length());
            String credentials = new String(Base64.getDecoder().decode(base64Credentials),
                    StandardCharsets.UTF_8);
            String[] parts = credentials.split(":", 2);

            if (parts.length != 2) {
                logger.warn("Invalid credentials format for request: {}", path);
                if (metricsService != null) {
                    metricsService.recordAuthenticationFailure();
                }
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid credentials format");
                return;
            }

            String username = parts[0];
            String password = parts[1];

            // Authenticate against trainee and trainer services
            boolean authenticated = traineeService.authenticateTrainee(username, password) ||
                    trainerService.authenticateTrainer(username, password);

            if (!authenticated) {
                logger.warn("Authentication failed for user: {}", username);
                if (metricsService != null) {
                    metricsService.recordAuthenticationFailure();
                }
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid credentials");
                return;
            }

            // Store username in request for controllers to use
            request.setAttribute("authenticatedUsername", username);

            if (metricsService != null) {
                metricsService.recordAuthenticationSuccess();
                metricsService.incrementActiveUsers();
            }

            logger.info("User authenticated successfully: {}", username);

            try {
                filterChain.doFilter(request, response);
            } finally {
                if (metricsService != null) {
                    metricsService.decrementActiveUsers();
                }
            }

        } catch (IllegalArgumentException e) {
            logger.error("Invalid Base64 encoding in Authorization header", e);
            if (metricsService != null) {
                metricsService.recordAuthenticationFailure();
            }
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid credentials encoding");
        } catch (Exception e) {
            logger.error("Authentication error", e);
            if (metricsService != null) {
                metricsService.recordAuthenticationFailure();
            }
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed");
        }
    }

    private boolean isPublicPath(String path, String method) {
        // Only POST registration endpoints are considered public
        if (!"POST".equalsIgnoreCase(method)) {
            return false;
        }
        return PUBLIC_PATHS.contains(path);
    }

    private boolean isExcludedPath(String path) {
        return EXCLUDED_PATH_PREFIXES.stream().anyMatch(path::startsWith);
    }
}

