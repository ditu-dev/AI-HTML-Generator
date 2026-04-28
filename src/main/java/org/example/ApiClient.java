package org.example;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
public class ApiClient {

    private static final String API_KEY_ENV = "GEMINI_API_KEY";
    private static final Path CONFIG_PATH = Path.of("config.properties");
    private static final String MODEL_NAME = "gemini-2.5-flash";
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1500L;
    private final HttpClient client = HttpClient.newHttpClient();

    public String sendRequest(String prompt) {
        try {
            String apiKey = loadApiKey();
            if (apiKey == null || apiKey.isBlank()) {
                return "Missing API key. Set the " + API_KEY_ENV + " environment variable or add api.key to config.properties and run the app again.";
            }

            JSONObject body = new JSONObject()
                    .put("contents", new JSONArray().put(
                            new JSONObject().put("parts", new JSONArray().put(
                                    new JSONObject().put("text", prompt)
                            ))
                    ));

            String requestBody = body.toString();
            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                HttpResponse<String> response = sendHttpRequest(apiKey, requestBody);
                if (response.statusCode() == 503 && attempt < MAX_RETRIES) {
                    Thread.sleep(RETRY_DELAY_MS * attempt);
                    continue;
                }

                if (response.statusCode() == 503) {
                    return "The AI service is temporarily overloaded. Please try again in a few moments.";
                }

                if (response.statusCode() >= 400) {
                    return "API request failed (%d): %s".formatted(response.statusCode(), response.body());
                }

                return response.body();
            }
            return "The AI service could not be reached after multiple attempts.";

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private HttpResponse<String> sendHttpRequest(String apiKey, String requestBody)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL_NAME + ":generateContent?key=" + apiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String loadApiKey() throws IOException {
        String envKey = System.getenv(API_KEY_ENV);
        if (envKey != null && !envKey.isBlank()) {
            return envKey;
        }

        if (!Files.exists(CONFIG_PATH)) {
            return null;
        }

        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(CONFIG_PATH)) {
            properties.load(inputStream);
        }
        return properties.getProperty("api.key");
    }
}
