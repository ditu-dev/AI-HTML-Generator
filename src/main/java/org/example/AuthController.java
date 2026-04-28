package org.example;

import jakarta.validation.Valid;
import org.example.api.AuthRequest;
import org.example.api.AuthResponse;
import org.example.api.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRequest request) {
        String message = authService.register(request.username(), request.password());
        boolean success = message.startsWith("Account created");
        HttpStatus status = success ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(new AuthResponse(success, message, authService.getAccountsFileLocation()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        String loginError = authService.authenticate(request.username(), request.password());
        if (loginError == null) {
            return ResponseEntity.ok(new AuthResponse(true, "Login successful.", authService.getAccountsFileLocation()));
        }

        HttpStatus status = loginError.startsWith("Too many failed attempts")
                ? HttpStatus.TOO_MANY_REQUESTS
                : HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status)
                .body(new AuthResponse(false, loginError, authService.getAccountsFileLocation()));
    }

    @GetMapping("/accounts-location")
    public MessageResponse getAccountsLocation() {
        return new MessageResponse(authService.getAccountsFileLocation());
    }
}
