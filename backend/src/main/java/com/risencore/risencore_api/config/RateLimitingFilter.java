package com.risencore.risencore_api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.risencore.risencore_api.exception.ErrorResponseDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

    @Value("${app.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${app.rate-limit.demo-per-hour:3}")
    private int demoPerHour;

    @Value("${app.rate-limit.auth-per-minute:10}")
    private int authPerMinute;

    @Value("${app.rate-limit.write-per-minute:40}")
    private int writePerMinute;

    @Value("${app.rate-limit.read-per-minute:120}")
    private int readPerMinute;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        if (!enabled || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        if ("/api/health".equals(path) || !path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        RateRule rule = resolveRule(path, request.getMethod());
        String clientIp = resolveClientIp(request);
        String key = rule.bucket() + ":" + clientIp;

        long nowMillis = System.currentTimeMillis();
        if (counters.size() > MAX_TRACKED_KEYS) {
            counters.entrySet().removeIf(entry -> entry.getValue().isExpired(nowMillis));
        }

        WindowCounter counter =
                counters.compute(
                        key,
                        (k, existing) -> {
                            if (existing == null || existing.isExpired(nowMillis)) {
                                return new WindowCounter(nowMillis + rule.windowMillis(), 1);
                            }
                            existing.increment();
                            return existing;
                        });

        if (counter.count() > rule.limit()) {
            long retryAfterSeconds = Math.max(1L, (counter.expiresAtMillis() - nowMillis) / 1000L);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ErrorResponseDTO error =
                    new ErrorResponseDTO(
                            HttpStatus.TOO_MANY_REQUESTS.value(),
                            "Too Many Requests",
                            "Rate limit exceeded. Please wait before trying again.",
                            path);
            objectMapper.writeValue(response.getWriter(), error);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private RateRule resolveRule(String path, String method) {
        if ("/api/auth/demo".equals(path) && "POST".equalsIgnoreCase(method)) {
            return new RateRule("demo", demoPerHour, Duration.ofHours(1).toMillis());
        }
        if (path.startsWith("/api/auth/")) {
            return new RateRule("auth", authPerMinute, Duration.ofMinutes(1).toMillis());
        }
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)) {
            return new RateRule("read", readPerMinute, Duration.ofMinutes(1).toMillis());
        }
        return new RateRule("write", writePerMinute, Duration.ofMinutes(1).toMillis());
    }

    private String resolveClientIp(HttpServletRequest request) {
        String cfIp = request.getHeader("CF-Connecting-IP");
        if (cfIp != null && !cfIp.isBlank()) {
            return cfIp.trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    private record RateRule(String bucket, int limit, long windowMillis) {}

    private static final class WindowCounter {
        private final long expiresAtMillis;
        private int count;

        private WindowCounter(long expiresAtMillis, int initialCount) {
            this.expiresAtMillis = expiresAtMillis;
            this.count = initialCount;
        }

        private synchronized void increment() {
            this.count++;
        }

        private synchronized int count() {
            return this.count;
        }

        private long expiresAtMillis() {
            return this.expiresAtMillis;
        }

        private boolean isExpired(long nowMillis) {
            return nowMillis >= this.expiresAtMillis;
        }
    }
}
