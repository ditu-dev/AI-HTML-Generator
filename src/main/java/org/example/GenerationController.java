package org.example;

import jakarta.validation.Valid;
import org.example.api.GenerateRequest;
import org.example.api.GenerateResponse;
import org.example.api.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/generate")
public class GenerationController {

    private final RealAiService aiService;
    private final AuthService authService;

    public GenerationController(RealAiService aiService, AuthService authService) {
        this.aiService = aiService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<?> generate(@Valid @RequestBody GenerateRequest request) {
        String loginError = authService.authenticate(request.username(), request.password());
        if (loginError != null) {
            HttpStatus status = loginError.startsWith("Too many failed attempts")
                    ? HttpStatus.TOO_MANY_REQUESTS
                    : HttpStatus.UNAUTHORIZED;
            return ResponseEntity.status(status).body(new MessageResponse(loginError));
        }

        String html = aiService.generate(request.prompt());
        String mode = html.startsWith("<!DOCTYPE html>") || html.startsWith("<html")
                ? "html"
                : "message";
        return ResponseEntity.ok(new GenerateResponse(request.prompt(), html, mode));
    }
}
