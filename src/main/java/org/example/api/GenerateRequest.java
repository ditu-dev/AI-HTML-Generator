package org.example.api;

import jakarta.validation.constraints.NotBlank;

public record GenerateRequest(
        @NotBlank(message = "username is required") String username,
        @NotBlank(message = "password is required") String password,
        @NotBlank(message = "prompt is required") String prompt
) {
}
