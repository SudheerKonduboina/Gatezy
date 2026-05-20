package com.gatezy.common.security;

import com.gatezy.common.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Rate limit configurations: path prefix -> {capacity, refill tokens, duration in minutes}
    private static final Map<String, int[]> RATE_LIMITS = Map.of(
            "/api/v1/auth/login", new int[]{5, 5, 1},        // 5 per minute
            "/api/v1/auth/register", new int[]{3, 3, 60},     // 3 per hour
            "/api/v1/auth/refresh", new int[]{20, 20, 1},     // 20 per minute
            "/api/v1/auth/verify-email", new int[]{10, 10, 60} // 10 per hour
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        int[] config = null;
        for (Map.Entry<String, int[]> entry : RATE_LIMITS.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                config = entry.getValue();
                break;
            }
        }

        if (config == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        String bucketKey = path + ":" + clientIp;

        int[] finalConfig = config;
        Bucket bucket = buckets.computeIfAbsent(bucketKey, k -> createBucket(finalConfig));

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            log.warn("Rate limit exceeded for IP={} on path={}", clientIp, path);
            response.setHeader("Retry-After", String.valueOf(config[2] * 60));
            throw new RateLimitExceededException(
                    String.format("Rate limit exceeded for %s. Try again in %d minute(s).", path, config[2]));
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return RATE_LIMITS.keySet().stream().noneMatch(path::startsWith);
    }

    private Bucket createBucket(int[] config) {
        Bandwidth limit = Bandwidth.classic(
                config[0],
                Refill.intervally(config[1], Duration.ofMinutes(config[2]))
        );
        return Bucket.builder().addLimit(limit).build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
