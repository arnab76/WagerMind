package com.wagermind.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

public final class JsonUtil {

    private static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

    private JsonUtil() {
        // Prevent object creation.
    }

    /**
     * Converts a Java object into a JSON string.
     *
     * @param object Java object
     * @return JSON representation
     */
    public static String toJson(Object object) {

        if (object == null) {
            return "null";
        }

        return GSON.toJson(object);
    }

    /**
     * Converts a JSON string into a Java object.
     *
     * @param json JSON string
     * @param classType target Java class
     * @return converted Java object
     */
    public static <T> T fromJson(
            String json,
            Class<T> classType) {

        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "JSON input cannot be null or empty."
            );
        }

        if (classType == null) {
            throw new IllegalArgumentException(
                    "Target class cannot be null."
            );
        }

        return GSON.fromJson(json, classType);
    }

    /**
     * Parses a JSON string into a JsonElement.
     */
    public static JsonElement parse(String json) {

        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "JSON input cannot be null or empty."
            );
        }

        return JsonParser.parseString(json);
    }

    /**
     * Parses a JSON string into a JsonObject.
     */
    public static JsonObject parseObject(String json) {

        JsonElement element = parse(json);

        if (!element.isJsonObject()) {
            throw new JsonSyntaxException(
                    "Expected a JSON object."
            );
        }

        return element.getAsJsonObject();
    }

    /**
     * Checks whether a string contains valid JSON.
     */
    public static boolean isValidJson(String json) {

        if (json == null || json.trim().isEmpty()) {
            return false;
        }

        try {
            JsonParser.parseString(json);
            return true;

        } catch (JsonSyntaxException | IllegalStateException e) {
            return false;
        }
    }

    /**
     * Returns the shared Gson instance.
     */
    public static Gson getGson() {
        return GSON;
    }
}