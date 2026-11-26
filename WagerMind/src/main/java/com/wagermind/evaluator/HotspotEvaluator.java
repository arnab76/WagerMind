package com.wagermind.evaluator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class HotspotEvaluator {

    /**
     * Evaluates a hotspot answer using coordinate tolerance.
     *
     * @param submittedAnswer submitted JSON coordinates
     * @param correctAnswer correct JSON coordinates
     * @param tolerance allowed coordinate difference
     * @return true if both coordinates are within tolerance
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer,
            double tolerance) {

        if (submittedAnswer == null
                || correctAnswer == null
                || !Double.isFinite(tolerance)
                || tolerance < 0) {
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

            JsonObject submitted = submittedJson.getAsJsonObject();
            JsonObject correct = correctJson.getAsJsonObject();

            if (!submitted.has("x") || !submitted.has("y")
                    || !correct.has("x") || !correct.has("y")) {
                return false;
            }

            double submittedX = submitted.get("x").getAsDouble();
            double submittedY = submitted.get("y").getAsDouble();

            double correctX = correct.get("x").getAsDouble();
            double correctY = correct.get("y").getAsDouble();

            if (!Double.isFinite(submittedX)
                    || !Double.isFinite(submittedY)
                    || !Double.isFinite(correctX)
                    || !Double.isFinite(correctY)) {
                return false;
            }

            return Math.abs(submittedX - correctX) <= tolerance
                    && Math.abs(submittedY - correctY) <= tolerance;

        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Evaluates a hotspot answer with exact coordinates.
     */
    public boolean evaluateExact(
            String submittedAnswer,
            String correctAnswer) {

        return evaluate(submittedAnswer, correctAnswer, 0.0);
    }
}