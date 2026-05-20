package com.gatezy.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitConfig {

    private LimitConfig login = new LimitConfig(5, 5, 1);
    private LimitConfig register = new LimitConfig(3, 3, 60);
    private LimitConfig refresh = new LimitConfig(20, 20, 1);
    private LimitConfig verifyEmail = new LimitConfig(10, 10, 60);

    @Data
    public static class LimitConfig {
        private int capacity;
        private int refillTokens;
        private int refillDurationMinutes;

        public LimitConfig() {}

        public LimitConfig(int capacity, int refillTokens, int refillDurationMinutes) {
            this.capacity = capacity;
            this.refillTokens = refillTokens;
            this.refillDurationMinutes = refillDurationMinutes;
        }
    }
}
