package com.wagermind.service;

import com.wagermind.dao.QuizAttemptDAO;
import com.wagermind.dao.QuizDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.Quiz;
import com.wagermind.model.QuizAttempt;
import com.wagermind.util.Constants;

public class QuizAttemptService {

    private final QuizAttemptDAO attemptDAO;
    private final QuizDAO quizDAO;

    public QuizAttemptService() {
        this.attemptDAO = new QuizAttemptDAO();
        this.quizDAO = new QuizDAO();
    }

    public QuizAttemptService(
            QuizAttemptDAO attemptDAO,
            QuizDAO quizDAO) {

        if (attemptDAO == null || quizDAO == null) {
            throw new IllegalArgumentException(
                    "DAOs cannot be null."
            );
        }

        this.attemptDAO = attemptDAO;
        this.quizDAO = quizDAO;
    }

    /**
     * Starts a new attempt for a quiz.
     *
     * @return generated attempt ID
     */
    public int startAttempt(int quizId, int userId) {

        if (quizId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid quiz or user ID."
            );
        }

        Quiz quiz = quizDAO.findById(quizId);

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found."
            );
        }

        if (quiz.getUserId() != userId) {
            throw new ValidationException(
                    "You are not authorized to start this quiz."
            );
        }

        QuizAttempt attempt = new QuizAttempt();

        attempt.setQuizId(quizId);
        attempt.setUserId(userId);
        attempt.setStatus(Constants.ATTEMPT_IN_PROGRESS);

        return attemptDAO.create(attempt);
    }

    /**
     * Completes an attempt after verifying ownership.
     */
    public boolean completeAttempt(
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

        return attemptDAO.completeAttempt(attemptId);
    }

    /**
     * Checks whether an attempt belongs to a user.
     */
    public boolean belongsToUser(
            int attemptId,
            int userId) {

        if (attemptId <= 0 || userId <= 0) {
            return false;
        }

        return attemptDAO.belongsToUser(
                attemptId,
                userId
        );
    }
}