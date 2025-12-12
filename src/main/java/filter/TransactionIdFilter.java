package filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that generates and manages transaction IDs for request tracing.
 * The transaction ID is stored in MDC (Mapped Diagnostic Context) and can be
 * used in log patterns to track all operations within a single request.
 */
public class TransactionIdFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(TransactionIdFilter.class);
    private static final String TRANSACTION_ID_KEY = "transactionId";
    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // Generate unique transaction ID
            String transactionId = UUID.randomUUID().toString().substring(0, 8);

            // Store in MDC for logging
            MDC.put(TRANSACTION_ID_KEY, transactionId);

            // Add to response header for client tracking
            response.addHeader(TRANSACTION_ID_HEADER, transactionId);

            logger.debug("Transaction started: {}", transactionId);

            filterChain.doFilter(request, response);

            logger.debug("Transaction completed: {}", transactionId);

        } finally {
            // Clean up MDC to prevent memory leaks
            MDC.clear();
        }
    }
}

