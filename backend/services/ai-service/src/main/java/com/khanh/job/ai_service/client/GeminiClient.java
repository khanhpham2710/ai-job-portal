package com.khanh.job.ai_service.client;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.khanh.job.ai_service.config.GeminiProperties;
import com.khanh.job.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class GeminiClient {

    private final Client genaiClient;
    private final GeminiProperties geminiProperties;
    private final ObjectMapper objectMapper;

    public <T> T generateJson(String systemInstruction, String prompt, Class<T> responseType) throws Exception {
        return callJson(systemInstruction, prompt, responseType);
    }

    public String generateText(String systemInstruction, String prompt) throws Exception {
        return callText(systemInstruction, prompt);
    }

    private <T> T callJson(String systemInstruction, String prompt, Class<T> responseType) throws Exception {
        try {
            GenerateContentConfig config =
                    buildConfig(systemInstruction, 0.3f, geminiProperties.getMaxOutputTokens(), true);

            GenerateContentResponse response =
                    genaiClient.models.generateContent(geminiProperties.getModel(), prompt, config);
            return objectMapper.readValue(response.text(), responseType);

        } catch (Exception e) {
            throw new Exception("failed to get response from gemini:" + e.getMessage());
        }
    }

    private String callText(String systemInstruction, String prompt) throws Exception {
        try {
            GenerateContentConfig config =
                    buildConfig(systemInstruction, 0.7f, geminiProperties.getMaxOutputTokens(), false);
            GenerateContentResponse response =
                    genaiClient.models.generateContent(geminiProperties.getModel(), prompt, config);

            String result = response.text();

            if (result == null || result.isBlank()) {
                throw new ValidationException(
                        "Gemini returned no text (finish reason: " + response.finishReason() + ")");
            }

            return result;

        } catch (Exception e) {
            throw new Exception("failed to get response from Gemini:" + e.getMessage());
        }
    }

    private GenerateContentConfig buildConfig(
            String systemInstruction, float temperature, int maxTokens, boolean jsonMode) {
        GenerateContentConfig.Builder builder =
                GenerateContentConfig.builder().temperature(temperature).maxOutputTokens(maxTokens);

        if (systemInstruction != null && !systemInstruction.isBlank()) {
            builder.systemInstruction(Content.fromParts(Part.fromText(systemInstruction)));
        }
        if (jsonMode) {
            builder.responseMimeType("application/json");
        }
        return builder.build();
    }
}
