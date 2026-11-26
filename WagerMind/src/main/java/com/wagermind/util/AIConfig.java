package com.wagermind.util;

public final class AIConfig {

    private static final String DEFAULT_BASE_URL =
            "http://localhost:11434";

    private static final String DEFAULT_MODEL =
            "llama3.2:1b";

    private static final int DEFAULT_TIMEOUT_SECONDS = 120;

    private AIConfig() {
        // Prevent object creation.
    }

    /**
     * Returns the Ollama server URL.
     */
    public static String getBaseUrl() {

        String url = System.getenv("WAGERMIND_OLLAMA_URL");

        if (url == null || url.trim().isEmpty()) {
            url = DEFAULT_BASE_URL;
        }

        return removeTrailingSlash(url.trim());
    }

    /**
     * Returns the configured Ollama model.
     */
    public static String getModel() {

        String model = System.getenv("WAGERMIND_OLLAMA_MODEL");

        if (model == null || model.trim().isEmpty()) {
            model = DEFAULT_MODEL;
        }

        return model.trim();
    }

    /**
     * Returns the AI request timeout in seconds.
     */
    public static int getTimeoutSeconds() {

        String timeout = System.getenv(
                "WAGERMIND_AI_TIMEOUT_SECONDS"
        );

        if (timeout == null || timeout.trim().isEmpty()) {
            return DEFAULT_TIMEOUT_SECONDS;
        }

        try {
            int seconds = Integer.parseInt(timeout.trim());

            if (seconds < 5 || seconds > 600) {
                return DEFAULT_TIMEOUT_SECONDS;
            }

            return seconds;

        } catch (NumberFormatException e) {
            return DEFAULT_TIMEOUT_SECONDS;
        }
    }

    /**
     * Returns the Ollama generate API endpoint.
     */
    public static String getGenerateEndpoint() {
        return getBaseUrl() + "/api/generate";
    }

    /**
     * Returns the Ollama chat API endpoint.
     */
    public static String getChatEndpoint() {
        return getBaseUrl() + "/api/chat";
    }

    /**
     * Removes trailing slashes from a URL.
     */
    private static String removeTrailingSlash(String url) {

        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }

        return url;
    }
}