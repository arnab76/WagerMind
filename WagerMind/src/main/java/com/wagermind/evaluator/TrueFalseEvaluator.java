package com.wagermind.evaluator;

import java.util.Locale;

public class TrueFalseEvaluator {

    /**
     * Evaluates a true/false answer.
     *
     * Accepted true values: true, yes, 1
     * Accepted false values: false, no, 0
     *
     * @param submittedAnswer answer submitted by the user
     * @param correctAnswer correct answer
     * @return true if both answers represent the same boolean value
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        Boolean submitted = parseBoolean(submittedAnswer);
        Boolean correct = parseBoolean(correctAnswer);

        if (submitted == null || correct == null) {
            return false;
        }

        return submitted.equals(correct);
    }

    /**
     * Converts supported answer formats into Boolean values.
     *
     * @param answer input answer
     * @return Boolean value, or null if the input is invalid
     */
    private Boolean parseBoolean(String answer) {

        String normalized = answer.trim().toLowerCase(Locale.ROOT);

        switch (normalized) {
            case "true":
            case "yes":
            case "1":
                return Boolean.TRUE;

            case "false":
            case "no":
            case "0":
                return Boolean.FALSE;

            default:
                return null;
        }
    }
}