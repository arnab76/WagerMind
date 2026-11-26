package com.wagermind.service;

import com.wagermind.dao.AttemptAnswerDAO;
import com.wagermind.dao.QuestionDAO;
import com.wagermind.dao.QuizAttemptDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.AttemptAnswer;
import com.wagermind.model.Question;
import com.wagermind.util.JsonUtil;

import java.util.List;

public class AttemptAnswerService {

    private final AttemptAnswerDAO answerDAO;
    private final QuizAttemptDAO attemptDAO;
    private final QuestionDAO questionDAO;

    public AttemptAnswerService() {
        this.answerDAO = new AttemptAnswerDAO();
        this.attemptDAO = new QuizAttemptDAO();
        this.questionDAO = new QuestionDAO();
    }

    public AttemptAnswerService(
            AttemptAnswerDAO answerDAO,
            QuizAttemptDAO attemptDAO,
            QuestionDAO questionDAO) {

        if (answerDAO == null
                || attemptDAO == null
                || questionDAO == null) {

            throw new IllegalArgumentException(
                    "DAOs cannot be null."
            );
        }

        this.answerDAO = answerDAO;
        this.attemptDAO = attemptDAO;
        this.questionDAO = questionDAO;
    }

    /**
     * Saves an answer submitted during an attempt.
     */
    public int saveAnswer(
            int attemptId,
            int questionId,
            String submittedAnswer,
            int userId) {

        validateIds(attemptId, questionId, userId);

        if (!attemptDAO.belongsToUser(attemptId, userId)) {
            throw new ValidationException(
                    "Attempt not found or access denied."
            );
        }

        if (submittedAnswer == null
                || submittedAnswer.trim().isEmpty()
                || !JsonUtil.isValidJson(submittedAnswer)) {

            throw new ValidationException(
                    "Submitted answer must be valid JSON."
            );
        }

        Question question = questionDAO.findById(questionId);

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        AttemptAnswer answer = new AttemptAnswer();

        answer.setAttemptId(attemptId);
        answer.setQuestionId(questionId);
        answer.setSubmittedAnswer(submittedAnswer);

        return answerDAO.create(answer);
    }

    /**
     * Retrieves all answers belonging to an attempt.
     */
    public List<AttemptAnswer> getAttemptAnswers(
            int attemptId,
            int userId) {

        if (attemptId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid attempt or user ID."
            );
        }

        if (!attemptDAO.belongsToUser(attemptId, userId)) {
            throw new ValidationException(
                    "Attempt not found or access denied."
            );
        }

        return answerDAO.findByAttemptId(attemptId);
    }

    /**
     * Deletes an answer after checking attempt ownership.
     */
    public boolean deleteAnswer(
            int answerId,
            int attemptId,
            int userId) {

        if (answerId <= 0 || attemptId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid answer, attempt or user ID."
            );
        }

        if (!attemptDAO.belongsToUser(attemptId, userId)) {
            throw new ValidationException(
                    "Attempt not found or access denied."
            );
        }

        AttemptAnswer answer = answerDAO.findById(answerId);

        if (answer == null || answer.getAttemptId() != attemptId) {
            throw new ValidationException(
                    "Answer not found."
            );
        }

        return answerDAO.delete(answerId);
    }

    private void validateIds(
            int attemptId,
            int questionId,
            int userId) {

        if (attemptId <= 0 || questionId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid attempt, question or user ID."
            );
        }
    }
}