package com.mycompany.myapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.domain.AiModel;
import com.mycompany.myapp.domain.AnalysisResult;
import com.mycompany.myapp.domain.NewsItem;
import com.mycompany.myapp.domain.enumeration.AnalysisStatus;
import com.mycompany.myapp.domain.enumeration.Sentiment;
import com.mycompany.myapp.repository.AiModelRepository;
import com.mycompany.myapp.repository.AnalysisResultRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiAnalysisService {

    @Value("${ai.openrouter.api-key:}")
    private String configuredApiKey;

    @Value("${ai.openrouter.model:openrouter/free}")
    private String configuredModel;

    @Value("${ai.openrouter.base-url:https://openrouter.ai/api/v1/chat/completions}")
    private String configuredBaseUrl;

    private final AnalysisResultRepository analysisResultRepository;
    private final AiModelRepository aiModelRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(15))
        .build();
    public AiAnalysisService(AnalysisResultRepository analysisResultRepository, AiModelRepository aiModelRepository) {
        this.analysisResultRepository = analysisResultRepository;
        this.aiModelRepository = aiModelRepository;
    }

    public void analyzeNews(NewsItem newsItem) {
        try {
            AiModel activeModel = aiModelRepository.findFirstByIsActiveTrueOrderByIdAsc().orElse(null);
            String apiKey = activeModel != null && activeModel.getApiKey() != null && !activeModel.getApiKey().isBlank()
                ? activeModel.getApiKey()
                : configuredApiKey;
            String model = activeModel != null && activeModel.getModelName() != null && !activeModel.getModelName().isBlank()
                ? activeModel.getModelName()
                : configuredModel;
            String baseUrl = activeModel != null && activeModel.getBaseUrl() != null && !activeModel.getBaseUrl().isBlank()
                ? activeModel.getBaseUrl()
                : configuredBaseUrl;

            if (apiKey == null || apiKey.isBlank()) {
                saveFailed(newsItem, "AI API key is not configured. Add it in Entities → AI Model or set ai.openrouter.api-key.");
                return;
            }

            String prompt =
                """
                Ты система конкурентной разведки.

                Проанализируй новость и верни строго JSON без markdown и без дополнительного текста.

                Формат:
                {
                  "summary":"краткое содержание",
                  "sentiment":"POSITIVE|NEGATIVE|NEUTRAL",
                  "topic":"главная тема",
                  "entities":"через запятую основные компании, люди, продукты",
                  "riskSource":"если есть риск — кратко, иначе пустая строка"
                }

                Заголовок:
                %s

                Текст:
                %s
                """
                    .formatted(newsItem.getTitle(), newsItem.getOriginalText());

            String requestBody =
                """
                {
                  "model": %s,
                  "messages": [
                    {
                      "role": "user",
                      "content": %s
                    }
                  ],
                  "temperature": 0.2,
                  "response_format": {
                    "type": "json_object"
                  },
                  "plugins": [
                    {
                      "id": "response-healing"
                    }
                  ]
                }
                """
                    .formatted(
                        objectMapper.writeValueAsString(model),
                        objectMapper.writeValueAsString(prompt)
                    );

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(java.time.Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .header("HTTP-Referer", "http://localhost:8080")
                .header("X-Title", "CIjhipster")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                saveFailed(newsItem, "AI API HTTP " + response.statusCode() + ": " + response.body());
                return;
            }

            JsonNode root = objectMapper.readTree(response.body());

            if (root.has("error")) {
                saveFailed(newsItem, root.path("error").path("message").asText(response.body()));
                return;
            }

            JsonNode choice = root.path("choices").get(0);
            if (choice == null || choice.isMissingNode()) {
                saveFailed(newsItem, "AI API response does not contain choices[0]: " + response.body());
                return;
            }

            String json = choice.path("message").path("content").asText();
            JsonNode ai = objectMapper.readTree(stripMarkdownJson(json));

            AnalysisResult result = new AnalysisResult();
            result.setNewsItem(newsItem);
            result.setSummary(ai.path("summary").asText());
            result.setTopic(ai.path("topic").asText());
            result.setEntities(ai.path("entities").asText());
            result.setRiskSource(ai.path("riskSource").asText());
            result.setSentiment(parseSentiment(ai.path("sentiment").asText("NEUTRAL")));
            result.setStatus(AnalysisStatus.SUCCESS);
            result.setModelName(model);
            result.setAnalyzedAt(Instant.now());

            analysisResultRepository.save(result);
        } catch (Exception ex) {
            ex.printStackTrace();
            saveFailed(newsItem, ex.getMessage());
        }
    }


    public String testConnection() {
        try {
            AiModel activeModel = aiModelRepository.findFirstByIsActiveTrueOrderByIdAsc().orElse(null);
            String apiKey = activeModel != null && activeModel.getApiKey() != null && !activeModel.getApiKey().isBlank()
                ? activeModel.getApiKey()
                : configuredApiKey;
            String model = activeModel != null && activeModel.getModelName() != null && !activeModel.getModelName().isBlank()
                ? activeModel.getModelName()
                : configuredModel;
            String baseUrl = activeModel != null && activeModel.getBaseUrl() != null && !activeModel.getBaseUrl().isBlank()
                ? activeModel.getBaseUrl()
                : configuredBaseUrl;

            if (apiKey == null || apiKey.isBlank()) {
                return "AI API key is not configured.";
            }

            String requestBody =
                """
                {
                  "model": %s,
                  "messages": [
                    { "role": "user", "content": "Reply with OK only." }
                  ],
                  "temperature": 0
                }
                """.formatted(objectMapper.writeValueAsString(model));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .header("HTTP-Referer", "http://localhost:8080")
                .header("X-Title", "CIjhipster")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return "OK: AI connection works for model " + model;
            }
            return "AI API HTTP " + response.statusCode() + ": " + response.body();
        } catch (Exception ex) {
            return "AI connection failed: " + ex.getMessage();
        }
    }

    private Sentiment parseSentiment(String value) {
        try {
            return Sentiment.valueOf(value);
        } catch (Exception ex) {
            return Sentiment.NEUTRAL;
        }
    }

    private String stripMarkdownJson(String content) {
        if (content == null) {
            return "{}";
        }

        String cleaned = content.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst("\\s*```$", "");
        }
        return cleaned.trim();
    }

    private void saveFailed(NewsItem newsItem, String message) {
        AnalysisResult result = new AnalysisResult();
        result.setNewsItem(newsItem);
        result.setStatus(AnalysisStatus.FAILED);
        result.setSentiment(Sentiment.UNKNOWN);
        result.setAnalyzedAt(Instant.now());
        result.setErrorMessage(message);
        analysisResultRepository.save(result);
    }
}
