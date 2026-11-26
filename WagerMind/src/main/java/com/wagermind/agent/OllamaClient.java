package com.wagermind.agent;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wagermind.exception.AIException;
import com.wagermind.util.AIConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaClient {

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String model;
    private final int timeoutSeconds;

    public OllamaClient() {
        this(
                AIConfig.getBaseUrl(),
                AIConfig.getModel(),
                AIConfig.getTimeoutSeconds()
        );
    }

    public OllamaClient(
            String baseUrl,
            String model,
            int timeoutSeconds) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Ollama URL is required.");
        }

        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Ollama model is required.");
        }

        if (timeoutSeconds <= 0) {
            throw new IllegalArgumentException("Invalid timeout.");
        }

        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.model = model;
        this.timeoutSeconds = timeoutSeconds;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();
    }

    /**
     * Sends a prompt to Ollama and returns its generated response.
     */
    public String generate(String prompt) {

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty.");
        }

        try {
            JsonObject requestBody = new JsonObject();

            requestBody.addProperty("model", model);
            requestBody.addProperty("prompt", prompt);
            requestBody.addProperty("stream", false);

            JsonObject options = new JsonObject();
            options.addProperty("temperature", 0.3);

            requestBody.add("options", options);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/generate"))
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            requestBody.toString()
                    ))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {

                throw new AIException(
                        "Ollama returned HTTP status: "
                                + response.statusCode()
                );
            }

            JsonObject responseJson =
                    JsonParser.parseString(response.body())
                            .getAsJsonObject();

            if (!responseJson.has("response")
                    || responseJson.get("response").isJsonNull()) {

                throw new AIException(
                        "Ollama response does not contain generated text."
                );
            }

            return responseJson.get("response").getAsString();

        } catch (IOException e) {

            throw new AIException(
                    "Unable to communicate with Ollama: " + e.getMessage(),
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new AIException(
                    "Ollama request was interrupted.",
                    e
            );

        } catch (AIException e) {
            throw e;

        } catch (RuntimeException e) {

            throw new AIException(
                    "Unable to process Ollama response: " + e.getMessage(),
                    e
            );
        }
    }

    public String getModel() {
        return model;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}