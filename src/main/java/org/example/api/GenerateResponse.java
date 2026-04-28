package org.example.api;

public record GenerateResponse(
        String prompt,
        String html,
        String mode
) {
}
