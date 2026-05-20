package com.gatezy.health;

import com.gatezy.common.constants.ApiConstants;
import com.gatezy.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping(ApiConstants.HEALTH_ENDPOINT)
@Tag(name = "Health", description = "Health check endpoint")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = Map.of(
                "status", "UP",
                "timestamp", Instant.now().toString(),
                "version", "1.0.0",
                "service", "gatezy-backend"
        );
        return ResponseEntity.ok(ApiResponse.success(health, "Service is healthy"));
    }
}
