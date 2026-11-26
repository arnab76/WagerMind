package com.wagermind.evaluator;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumericalEvaluator {

    /**
     * Evaluates a numerical answer using an allowed tolerance.
     *
     * Example:
     * Submitted: 10.01
     * Correct:   10.00
     * Tolerance: 0.02
     * Result:    true
     *
     * @param submittedAnswer submitted numerical answer
     * @param correctAnswer correct numerical answer
     * @param tolerance maximum allowed difference
     * @return true if the difference is within tolerance
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer,
            BigDecimal tolerance) {

        if (submittedAnswer == null
                || correctAnswer == null
                || tolerance == null
                || tolerance.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        try {
            BigDecimal submitted =
                    new BigDecimal(submittedAnswer.trim());

            BigDecimal correct =
                    new BigDecimal(correctAnswer.trim());

            BigDecimal difference =
                    submitted.subtract(correct).abs();

            return difference.compareTo(tolerance) <= 0;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Evaluates a numerical answer with zero tolerance.
     */
    public boolean evaluateExact(
            String submittedAnswer,
            String correctAnswer) {

        return evaluate(
                submittedAnswer,
                correctAnswer,
                BigDecimal.ZERO
        );
    }

    /**
     * Evaluates a numerical answer with a decimal tolerance.
     */
    public boolean evaluate(
            String submittedAnswer,
            String correctAnswer,
            double tolerance) {

        if (!Double.isFinite(tolerance) || tolerance < 0) {
            return false;
        }

        return evaluate(
                submittedAnswer,
                correctAnswer,
                BigDecimal.valueOf(tolerance)
        );
    }

    /**
     * Rounds a numerical value to the requested decimal places.
     */
    public BigDecimal round(
            BigDecimal value,
            int decimalPlaces) {

        if (value == null || decimalPlaces < 0) {
            throw new IllegalArgumentException(
                    "Invalid value or decimal places."
            );
        }

        return value.setScale(
                decimalPlaces,
                RoundingMode.HALF_UP
        );
    }
}