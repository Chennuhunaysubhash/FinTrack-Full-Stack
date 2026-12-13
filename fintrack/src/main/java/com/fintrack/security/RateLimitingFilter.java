package com.fintrack.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final long WINDOW_MS = 60_000;

    private final Map<String, RateInfo> requestMap = new ConcurrentHashMap<>();

    private record RateInfo(int count, long windowStart) {
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String path = request.getRequestURI();

        // Only rate limit sensitive endpoints (auth endpoints)
        if (isSensitiveEndpoint(path)) {
            String key = clientIp + ":" + path;
            RateInfo info = requestMap.compute(key, (k, existing) -> {
                long now = Instant.now().toEpochMilli();
                if (existing == null || now - existing.windowStart() >= WINDOW_MS) {
                    return new RateInfo(1, now);
                }
                return new RateInfo(existing.count() + 1, existing.windowStart());
            });

            if (info.count() > MAX_REQUESTS_PER_MINUTE) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("""
                        {
                          "success": false,
                          "message": "Too many requests. Please try again later.",
                          "timestamp": "%s"
                        }
                        """.formatted(Instant.now().toString()));
                return;
            }
        }

        filterChain.doFilter(request, response);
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

    private boolean isSensitiveEndpoint(String path) {
        return path.startsWith("/api/auth/")
                || path.startsWith("/api/users/")
                || path.startsWith("/api/files/upload");
    }
}
