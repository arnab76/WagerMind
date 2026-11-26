package com.wagermind.evaluator;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class OrderingEvaluator {

    /**
     * Evaluates an ordering question.
     *
     * Expected format:
     * Submitted: ["Step 1", "Step 2", "Step 3"]
     * Correct:   ["Step 1", "Step 2", "Step 3"]
     *
     * @param submittedAnswer JSON array containing the submitted order
     * @param correctAnswer JSON array containing the correct order
     * @return true if both arrays contain the same elements in the same order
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

            if (!submittedJson.isJsonArray()
                    || !correctJson.isJsonArray()) {
                return false;
            }

            JsonArray submittedArray = submittedJson.getAsJsonArray();
            JsonArray correctArray = correctJson.getAsJsonArray();

            if (submittedArray.size() != correctArray.size()) {
                return false;
            }

            for (int i = 0; i < submittedArray.size(); i++) {

                JsonElement submittedElement = submittedArray.get(i);
                JsonElement correctElement = correctArray.get(i);

                if (!submittedElement.equals(correctElement)) {
                    return false;
                }
            }

            return true;

        } catch (RuntimeException e) {
            return false;
        }
    }
}