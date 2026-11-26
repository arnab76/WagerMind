package com.wagermind.evaluator;

import java.text.Normalizer;

public class FillBlankEvaluator {

    /**
     * Evaluates a fill-in-the-blank answer.
     *
     * @param submittedAnswer answer submitted by the user
     * @param correctAnswer expected correct answer
     * @return true if the answers match
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer) {

        if (submittedAnswer == null || correctAnswer == null) {
            return false;
        }

        String submitted = normalize(submittedAnswer);
        String correct = normalize(correctAnswer);

        return submitted.equals(correct);
    }

    /**
     * Normalizes text before comparison.
     */
    private String normalize(String value) {

        String normalized = Normalizer.normalize(
                value.trim(),
                Normalizer.Form.NFKC
        );

        return normalized
                .replaceAll("\\s+", " ")
                .toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Evaluates an answer against multiple accepted answers.
     */
    public boolean evaluateAgainstAlternatives(
            String submittedAnswer,
            String[] acceptedAnswers) {

        if (submittedAnswer == null
                || acceptedAnswers == null
                || acceptedAnswers.length == 0) {
            return false;
        }

        for (String acceptedAnswer : acceptedAnswers) {

            if (acceptedAnswer != null
                    && evaluate(submittedAnswer, acceptedAnswer)) {
                return true;
            }
        }

        return false;
    }
}