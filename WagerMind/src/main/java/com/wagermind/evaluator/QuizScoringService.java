package com.wagermind.evaluator;

import com.wagermind.model.AttemptAnswer;
import com.wagermind.model.Question;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizScoringService {

    private final AnswerEvaluator answerEvaluator;

    public QuizScoringService() {
        this.answerEvaluator = new AnswerEvaluator();
    }

    public QuizScoringService(AnswerEvaluator answerEvaluator) {

        if (answerEvaluator == null) {
            throw new IllegalArgumentException(
                    "AnswerEvaluator cannot be null."
            );
        }

        this.answerEvaluator = answerEvaluator;
    }

    /**
     * Calculates the total possible marks for a quiz.
     */
    public BigDecimal calculateTotalMarks(
            List<Question> questions) {

        validateQuestions(questions);

        BigDecimal total = BigDecimal.ZERO;

        for (Question question : questions) {

            total = total.add(
                    BigDecimal.valueOf(question.getMarks())
            );
        }

        return total;
    }

    /**
     * Calculates marks earned for an attempt.
     */
    public BigDecimal calculateScore(
            List<Question> questions,
            List<AttemptAnswer> answers) {

        validateQuestions(questions);

        if (answers == null) {
            throw new IllegalArgumentException(
                    "Answer list cannot be null."
            );
        }

        Map<Integer, AttemptAnswer> answerMap = new HashMap<>();

        for (AttemptAnswer answer : answers) {

            if (answer != null) {
                answerMap.put(
                        answer.getQuestionId(),
                        answer
                );
            }
        }

        BigDecimal score = BigDecimal.ZERO;

        for (Question question : questions) {

            AttemptAnswer answer =
                    answerMap.get(question.getQuestionId());

            if (answer == null
                    || answer.getSubmittedAnswer() == null) {
                continue;
            }

            boolean correct = evaluateQuestion(
                    question,
                    answer.getSubmittedAnswer()
            );

            answer.setCorrect(correct);

            BigDecimal marks = correct
                    ? BigDecimal.valueOf(question.getMarks())
                    : BigDecimal.ZERO;

            answer.setMarksAwarded(marks);

            score = score.add(marks);
        }

        return score;
    }

    /**
     * Calculates accuracy as a percentage.
     */
    public BigDecimal calculateAccuracy(
            BigDecimal score,
            BigDecimal totalMarks) {

        if (score == null
                || totalMarks == null
                || totalMarks.compareTo(BigDecimal.ZERO) <= 0) {

            return BigDecimal.ZERO;
        }

        return score.multiply(BigDecimal.valueOf(100))
                .divide(
                        totalMarks,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Evaluates an individual question.
     */
    private boolean evaluateQuestion(
            Question question,
            String submittedAnswer) {

        String type = question.getQuestionType();

        if (type == null || question.getCorrectAnswer() == null) {
            return false;
        }

        switch (type) {

            case "TRUE_FALSE":

                return answerEvaluator.evaluateTrueFalse(
                        submittedAnswer,
                        question.getCorrectAnswer()
                );

            case "NUMERICAL":

                return answerEvaluator.evaluateNumerical(
                        submittedAnswer,
                        question.getCorrectAnswer(),
                        0.01
                );

            case "FILL_BLANK":

                return answerEvaluator.evaluateText(
                        submittedAnswer,
                        question.getCorrectAnswer()
                );

            default:

                return answerEvaluator.evaluate(
                        submittedAnswer,
                        question.getCorrectAnswer()
                );
        }
    }

    private void validateQuestions(List<Question> questions) {

        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException(
                    "Question list cannot be empty."
            );
        }

        for (Question question : questions) {

            if (question == null) {
                throw new IllegalArgumentException(
                        "Question list contains a null question."
                );
            }

            if (question.getMarks() <= 0) {
                throw new IllegalArgumentException(
                        "Every question must have positive marks."
                );
            }
        }
    }
}