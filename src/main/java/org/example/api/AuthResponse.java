package org.example.api;

public record AuthResponse(
        boolean success,
        String message,
        String accountsFile
) {
}
