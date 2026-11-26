package com.wagermind.evaluator;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.HashSet;
import java.util.Set;

public class MultipleResponseEvaluator {

    /**
     * Evaluates a multiple-response answer.
     *
     * Example:
     * Submitted: ["A", "C", "B"]
     * Correct:   ["B", "A", "C"]
     *
     * Result: true
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        try {

            JsonElement submittedJson =
                    JsonParser.parseString(submittedAnswer.trim());

            JsonElement correctJson =
                    JsonParser.parseString(correctAnswer.trim());

            if (!submittedJson.isJsonArray()
                    || !correctJson.isJsonArray()) {
                return false;
            }

            JsonArray submittedArray = submittedJson.getAsJsonArray();
            JsonArray correctArray = correctJson.getAsJsonArray();

            Set<String> submittedValues =
                    convertToSet(submittedArray);

            Set<String> correctValues =
                    convertToSet(correctArray);

            return submittedValues.size() == submittedArray.size()
                    && correctValues.size() == correctArray.size()
                    && submittedValues.equals(correctValues);

        } catch (RuntimeException e) {

            return false;
        }
    }

    /**
     * Converts JSON array values into a set.
     */
    private Set<String> convertToSet(JsonArray array) {

        Set<String> values = new HashSet<>();

        for (JsonElement element : array) {

            if (element == null || element.isJsonNull()) {
                values.add("null");
            } else {
                values.add(element.toString());
            }
        }

        return values;
    }
}