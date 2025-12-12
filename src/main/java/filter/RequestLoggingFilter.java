package filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Filter that logs REST API call details including:
 * - Endpoint called
 * - HTTP method
 * - Request parameters
 * - Response status
 */
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();

        // Log incoming request
        logger.info(">>> {} {} {}", method, uri, queryString != null ? "?" + queryString : "");

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = responseWrapper.getStatus();

            // Log request body for POST/PUT/PATCH (only if content exists)
            if (("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method))
                    && requestWrapper.getContentLength() > 0) {
                String requestBody = getRequestBody(requestWrapper);
                if (!requestBody.isEmpty()) {
                    logger.debug("Request Body: {}", requestBody);
                }
            }

            // Log response
            if (status >= 400) {
                String responseBody = getResponseBody(responseWrapper);
                logger.warn("<<< {} {} - Status: {} - Duration: {}ms - Response: {}",
                        method, uri, status, duration, responseBody);
            } else {
                logger.info("<<< {} {} - Status: {} - Duration: {}ms",
                        method, uri, status, duration);
            }

            // Copy body back to response (required for ContentCachingResponseWrapper)
            responseWrapper.copyBodyToResponse();
        }
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > 0) {
            return new String(content, StandardCharsets.UTF_8);
        }
        return "";
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0) {
            String body = new String(content, StandardCharsets.UTF_8);
            // Truncate long responses
            return body.length() > 500 ? body.substring(0, 500) + "..." : body;
        }
        return "";
    }
}

