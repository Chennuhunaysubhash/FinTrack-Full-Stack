package com.fintrack.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, 1024 * 32);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        String correlationId = wrappedRequest.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        String requestId = wrappedRequest.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }

        // Set correlation ID in MDC for structured logging
        org.slf4j.MDC.put("correlation.id", correlationId);
        org.slf4j.MDC.put("request.id", requestId);
        org.slf4j.MDC.put("request.method", wrappedRequest.getMethod());
        org.slf4j.MDC.put("request.uri", wrappedRequest.getRequestURI());
        org.slf4j.MDC.put("client.ip", getClientIp(wrappedRequest));

        long startTime = Instant.now().toEpochMilli();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            wrappedResponse.copyBodyToResponse();

            long duration = Instant.now().toEpochMilli() - startTime;
            int status = wrappedResponse.getStatus();

            org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(CorrelationIdFilter.class);
            logger.info("{} {} {} {} {}ms",
                    wrappedRequest.getMethod(),
                    wrappedRequest.getRequestURI(),
                    status,
                    correlationId,
                    duration);

            wrappedResponse.addHeader(CORRELATION_ID_HEADER, correlationId);
            wrappedResponse.addHeader(REQUEST_ID_HEADER, requestId);

            org.slf4j.MDC.clear();
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health")
                || path.startsWith("/actuator/info")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.equals("/favicon.ico");
    }
}
