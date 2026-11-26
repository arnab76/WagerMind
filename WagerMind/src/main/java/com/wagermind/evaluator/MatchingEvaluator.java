package com.wagermind.evaluator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Map;

public class MatchingEvaluator {

    /**
     * Evaluates a matching question.
     *
     * Both answers must be JSON objects containing
     * matching key-value pairs.
     *
     * @param submittedAnswer submitted JSON object
     * @param correctAnswer correct JSON object
     * @return true if all pairs match
     */
    public boolean evaluate(String submittedAnswer, String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        try {
            JsonElement submittedJson =
                    JsonParser.parseString(submittedAnswer.trim());

            JsonElement correctJson =
                    JsonParser.parseString(correctAnswer.trim());

            if (!submittedJson.isJsonObject()
                    || !correctJson.isJsonObject()) {
                return false;
            }

            JsonObject submittedObject = submittedJson.getAsJsonObject();
            JsonObject correctObject = correctJson.getAsJsonObject();

            if (submittedObject.size() != correctObject.size()) {
                return false;
            }

            for (Map.Entry<String, JsonElement> entry
                    : correctObject.entrySet()) {

                String key = entry.getKey();

                if (!submittedObject.has(key)) {
                    return false;
                }

                JsonElement submittedValue = submittedObject.get(key);
                JsonElement correctValue = entry.getValue();

                if (!submittedValue.equals(correctValue)) {
                    return false;
                }
            }

            return true;

        } catch (RuntimeException e) {
            return false;
        }
    }
}