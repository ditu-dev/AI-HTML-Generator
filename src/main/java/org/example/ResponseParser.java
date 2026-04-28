package org.example;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import org.springframework.stereotype.Component;

@Component
public class ResponseParser {

    public String extractHTML(String responseText) {
        if (responseText == null || responseText.isBlank()) {
            return "The AI service returned an empty response.";
        }

        if (responseText.startsWith("Error:")
                || responseText.startsWith("API request failed")
                || responseText.startsWith("Missing API key.")
                || responseText.startsWith("The AI service is temporarily overloaded.")) {
            return responseText;
        }

        try {
            JSONObject json = new JSONObject(responseText);

            if (json.has("error")) {
                JSONObject error = json.getJSONObject("error");
                String message = error.optString("message", "Unknown API error.");
                return "AI service error: " + message;
            }

            JSONArray candidates = json.optJSONArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "AI service returned an unexpected response:\n" + responseText;
            }

            JSONObject first = candidates.getJSONObject(0);
            JSONObject content = first.optJSONObject("content");
            if (content == null) {
                return "AI service returned a candidate without content:\n" + responseText;
            }

            JSONArray parts = content.optJSONArray("parts");
            if (parts == null || parts.isEmpty()) {
                return "AI service returned content without text parts:\n" + responseText;
            }

            String text = parts.getJSONObject(0).optString("text", "");
            if (text.isBlank()) {
                return "AI service returned an empty text response.";
            }

            return text.replace("```html", "")
                    .replace("```", "")
                    .trim();
        } catch (JSONException e) {
            return "Could not parse AI response: " + e.getMessage() + "\n\nRaw response:\n" + responseText;
        }
    }
}
