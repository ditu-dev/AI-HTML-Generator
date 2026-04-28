package org.example.api;

public record HealthResponse(
        String status,
        String service
) {
}
