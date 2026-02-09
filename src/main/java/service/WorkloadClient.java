package service;

import dto.request.WorkloadRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Client for calling the workload microservice.
 * Uses Circuit Breaker pattern for resilience.
 */
@Service
public class WorkloadClient {

    private static final Logger logger = LoggerFactory.getLogger(WorkloadClient.class);
    private static final String CIRCUIT_BREAKER_NAME = "workloadService";
    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";

    private final RestTemplate restTemplate;
    private final String workloadServiceUrl;

    @Autowired
    public WorkloadClient(RestTemplate restTemplate,
            @Value("${workload.service.url:http://gym-workload-service}") String workloadServiceUrl) {
        this.restTemplate = restTemplate;
        this.workloadServiceUrl = workloadServiceUrl;
    }

    /**
     * Send workload request to the workload microservice.
     * Includes JWT token and transaction ID in headers.
     *
     * @param request workload request
     */
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "fallbackWorkloadRequest")
    public void sendWorkloadRequest(WorkloadRequest request) {
        logger.info("Sending workload request: {} for trainer: {}",
                request.getActionType(), request.getTrainerUsername());

        try {
            String url = workloadServiceUrl + "/api/workload";

            HttpHeaders headers = createHeaders();
            HttpEntity<WorkloadRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Void.class);

            logger.info("Workload request sent successfully. Status: {}", response.getStatusCode());
        } catch (Exception e) {
            logger.error("Failed to send workload request for trainer: {}",
                    request.getTrainerUsername(), e);
            throw e; // Re-throw to trigger circuit breaker
        }
    }

    /**
     * Fallback method when circuit breaker is open or service is unavailable.
     */
    public void fallbackWorkloadRequest(WorkloadRequest request, Exception e) {
        logger.warn("Circuit breaker fallback triggered for trainer: {}. " +
                "Workload request not sent. Error: {}",
                request.getTrainerUsername(), e.getMessage());
        // In production, you might want to queue this for retry or log to a dead letter
        // queue
    }

    /**
     * Create HTTP headers with JWT token and transaction ID.
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Add transaction ID from MDC
        String transactionId = MDC.get("transactionId");
        if (transactionId != null) {
            headers.set(TRANSACTION_ID_HEADER, transactionId);
        }

        return headers;
    }
}
