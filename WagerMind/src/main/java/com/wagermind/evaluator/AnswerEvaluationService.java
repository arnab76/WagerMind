package com.wagermind.evaluator;

import com.wagermind.model.Question;
import com.wagermind.util.Constants;

import java.math.BigDecimal;

public class AnswerEvaluationService {

    private final AnswerEvaluator answerEvaluator;
    private final MultipleResponseEvaluator multipleResponseEvaluator;
    private final OrderingEvaluator orderingEvaluator;
    private final MatchingEvaluator matchingEvaluator;
    private final NumericalEvaluator numericalEvaluator;
    private final FillBlankEvaluator fillBlankEvaluator;
    private final TrueFalseEvaluator trueFalseEvaluator;

    public AnswerEvaluationService() {
        this.answerEvaluator = new AnswerEvaluator();
        this.multipleResponseEvaluator = new MultipleResponseEvaluator();
        this.orderingEvaluator = new OrderingEvaluator();
        this.matchingEvaluator = new MatchingEvaluator();
        this.numericalEvaluator = new NumericalEvaluator();
        this.fillBlankEvaluator = new FillBlankEvaluator();
        this.trueFalseEvaluator = new TrueFalseEvaluator();
    }

    /**
     * Evaluates a submitted answer according to its question type.
     *
     * For numerical questions, the correct answer may optionally
     * contain a JSON object with "value" and "tolerance".
     */
    public boolean evaluate(Question question, String submittedAnswer) {

        if (question == null
                || submittedAnswer == null
                || question.getCorrectAnswer() == null) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer();

        String questionType = question.getQuestionType();

        if (questionType == null) {
            return false;
        }

        switch (questionType) {

            case Constants.QUESTION_MCQ:
                return answerEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_MULTIPLE_RESPONSE:
                return multipleResponseEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_TRUE_FALSE:
                return trueFalseEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_FILL_BLANK:
                return fillBlankEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_MATCHING:
                return matchingEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_ORDERING:
                return orderingEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            case Constants.QUESTION_NUMERICAL:
                return numericalEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer,
                        BigDecimal.ZERO
                );

            case Constants.QUESTION_HOTSPOT:
                return answerEvaluator.evaluate(
                        submittedAnswer,
                        correctAnswer
                );

            default:
                return false;
        }
    }

    /**
     * Evaluates a numerical answer with a supplied tolerance.
     */
    public boolean evaluateNumerical(
            String submittedAnswer,
            String correctAnswer,
            BigDecimal tolerance) {

        return numericalEvaluator.evaluate(
                submittedAnswer,
                correctAnswer,
                tolerance
        );
    }
}