package com.wagermind.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class OllamaService {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/generate";

    private static final String MODEL = "llama3.2:1b";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    public String generateResponse(String prompt)
            throws IOException, InterruptedException {

        // Define the JSON schema for one quiz question.
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("additionalProperties", false);

        JsonObject properties = new JsonObject();

        // Question field
        JsonObject questionField = new JsonObject();
        questionField.addProperty("type", "string");
        properties.add("question", questionField);

        // Options field
        JsonObject optionsField = new JsonObject();
        optionsField.addProperty("type", "object");
        optionsField.addProperty("additionalProperties", false);

        JsonObject optionProperties = new JsonObject();

        for (String key : new String[]{"A", "B", "C", "D"}) {
            JsonObject option = new JsonObject();
            option.addProperty("type", "string");
            optionProperties.add(key, option);
        }

        optionsField.add("properties", optionProperties);

        JsonArray optionRequired = new JsonArray();
        optionRequired.add("A");
        optionRequired.add("B");
        optionRequired.add("C");
        optionRequired.add("D");

        optionsField.add("required", optionRequired);
        properties.add("options", optionsField);

        // Answer field
        JsonObject answerField = new JsonObject();
        answerField.addProperty("type", "string");

        JsonArray answerValues = new JsonArray();
        answerValues.add("A");
        answerValues.add("B");
        answerValues.add("C");
        answerValues.add("D");

        answerField.add("enum", answerValues);
        properties.add("answer", answerField);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("question");
        required.add("options");
        required.add("answer");

        schema.add("required", required);

        // Build Ollama request.
        JsonObject requestBody = new JsonObject();

        requestBody.addProperty("model", MODEL);
        requestBody.add("format", schema);

        JsonObject options = new JsonObject();
        options.addProperty("num_predict", 300);
        options.addProperty("temperature", 0.1);
        options.addProperty("repeat_penalty", 1.15);
        options.addProperty("repeat_last_n", 64);
        options.addProperty("top_k", 20);
        options.addProperty("top_p", 0.7);

        requestBody.add("options", options);
        requestBody.addProperty("prompt", prompt);
        requestBody.addProperty("stream", false);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofMinutes(3))
                .POST(HttpRequest.BodyPublishers.ofString(
                        requestBody.toString()
                ))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Ollama error: " + response.body()
            );
        }

        return response.body();
    }
}