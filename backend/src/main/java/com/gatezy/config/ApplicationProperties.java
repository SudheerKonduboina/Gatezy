package com.gatezy.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ApplicationProperties {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${jwt.secret:}")
    private String jwtSecret;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @PostConstruct
    public void validateProperties() {
        if ("prod".equalsIgnoreCase(activeProfile)) {
            if (jwtSecret == null || jwtSecret.isBlank() || jwtSecret.contains("default")) {
                throw new IllegalStateException(
                        "FATAL: JWT_SECRET must be set to a secure value in production. " +
                        "Do NOT use the default dev secret.");
            }
            if (jwtSecret.length() < 32) {
                throw new IllegalStateException(
                        "FATAL: JWT_SECRET must be at least 32 characters (256 bits) in production.");
            }
            if (dbPassword == null || dbPassword.isBlank()) {
                throw new IllegalStateException(
                        "FATAL: DB_PASSWORD must be set in production.");
            }
            log.info("Production environment validation passed");
        } else {
            log.info("Running in '{}' profile — skipping strict environment validation", activeProfile);
        }
    }
}
