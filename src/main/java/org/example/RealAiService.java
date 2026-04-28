package org.example;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class RealAiService implements AIService {

    private final ApiClient apiClient;
    private final ResponseParser parser;
    private final SimpleAIService fallbackService;

    public RealAiService(ApiClient apiClient, ResponseParser parser, SimpleAIService fallbackService) {
        this.apiClient = apiClient;
        this.parser = parser;
        this.fallbackService = fallbackService;
    }

    @Override
    public String generate(String prompt) {

        String fullPrompt = """
        Generate a clean HTML template.
        - Only return HTML
        - No markdown
        - Use placeholders like 'input title'

        User request: %s
        """.formatted(prompt);

        String response = apiClient.sendRequest(fullPrompt);
        if (isPlainTextFailure(response)) {
            return fallbackService.generate(prompt);
        }

        return parser.extractHTML(response);
    }

    private boolean isPlainTextFailure(String response) {
        return response == null
                || response.startsWith("Error:")
                || response.startsWith("API request failed")
                || response.startsWith("Missing API key.")
                || response.startsWith("The AI service is temporarily overloaded.");
    }
}
