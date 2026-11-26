package com.wagermind.evaluator;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class AnswerEvaluator {

    /**
     * Evaluates a submitted answer against the correct answer.
     *
     * Both values must be valid JSON strings.
     *
     * @param submittedAnswer user's submitted answer
     * @param correctAnswer correct answer
     * @return true if both JSON values match
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null
                || correctAnswer == null) {
            return false;
        }

        try {

            JsonElement submitted =
                    JsonParser.parseString(submittedAnswer.trim());

            JsonElement correct =
                    JsonParser.parseString(correctAnswer.trim());

            return submitted.equals(correct);

        } catch (RuntimeException e) {

            return false;
        }
    }

    /**
     * Evaluates a true/false answer.
     */
    public boolean evaluateTrueFalse(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        String submitted = submittedAnswer.trim()
                .replace("\"", "")
                .toLowerCase();

        String correct = correctAnswer.trim()
                .replace("\"", "")
                .toLowerCase();

        return submitted.equals(correct);
    }

    /**
     * Evaluates a numerical answer using a permitted tolerance.
     */
    public boolean evaluateNumerical(
            String submittedAnswer,
            String correctAnswer,
            double tolerance) {

        if (submittedAnswer == null
                || correctAnswer == null
                || tolerance < 0) {
            return false;
        }

        try {

            double submitted = Double.parseDouble(
                    submittedAnswer.trim()
            );

            double correct = Double.parseDouble(
                    correctAnswer.trim()
            );

            if (Double.isNaN(submitted)
                    || Double.isInfinite(submitted)
                    || Double.isNaN(correct)
                    || Double.isInfinite(correct)) {
                return false;
            }

            return Math.abs(submitted - correct) <= tolerance;

        } catch (NumberFormatException e) {

            return false;
        }
    }

    /**
     * Evaluates a text answer without considering letter case
     * or extra spaces.
     */
    public boolean evaluateText(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        String submitted = submittedAnswer.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase();

        String correct = correctAnswer.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase();

        return submitted.equals(correct);
    }
}