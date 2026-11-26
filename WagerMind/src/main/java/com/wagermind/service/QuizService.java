package com.wagermind.service;

import com.wagermind.dao.QuizDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.Quiz;
import com.wagermind.util.Constants;

import java.util.List;

public class QuizService {

    private final QuizDAO quizDAO;

    public QuizService() {
        this.quizDAO = new QuizDAO();
    }

    public QuizService(QuizDAO quizDAO) {

        if (quizDAO == null) {
            throw new IllegalArgumentException(
                    "QuizDAO cannot be null."
            );
        }

        this.quizDAO = quizDAO;
    }

    /**
     * Creates a new quiz.
     */
    public Quiz createQuiz(Quiz quiz) {

        validateQuiz(quiz);

        if (quiz.getUserId() <= 0) {
            throw new ValidationException(
                    "Invalid user ID."
            );
        }

        quizDAO.create(quiz);

        return quiz;
    }

    /**
     * Retrieves a quiz by ID.
     * Ensures that the quiz belongs to the requesting user.
     */
    public Quiz getQuiz(int quizId, int userId) {

        if (quizId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid quiz or user ID."
            );
        }

        Quiz quiz = quizDAO.findById(quizId);

        if (quiz == null || quiz.getUserId() != userId) {
            throw new ValidationException(
                    "Quiz not found or access denied."
            );
        }

        return quiz;
    }

    /**
     * Retrieves all quizzes belonging to a user.
     */
    public List<Quiz> getUserQuizzes(int userId) {

        if (userId <= 0) {
            throw new ValidationException(
                    "Invalid user ID."
            );
        }

        return quizDAO.findByUserId(userId);
    }

    /**
     * Updates an existing quiz.
     */
    public void updateQuiz(Quiz quiz, int userId) {

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz information is required."
            );
        }

        if (quiz.getQuizId() <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid quiz or user ID."
            );
        }

        getQuiz(quiz.getQuizId(), userId);

        validateQuiz(quiz);

        quizDAO.update(quiz);
    }

    /**
     * Deletes a quiz belonging to a user.
     */
    public void deleteQuiz(int quizId, int userId) {

        getQuiz(quizId, userId);

        quizDAO.delete(quizId);
    }

    /**
     * Checks whether a quiz belongs to a user.
     */
    public boolean belongsToUser(int quizId, int userId) {

        if (quizId <= 0 || userId <= 0) {
            return false;
        }

        return quizDAO.belongsToUser(quizId, userId);
    }

    /**
     * Validates quiz details before saving.
     */
    private void validateQuiz(Quiz quiz) {

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz information cannot be empty."
            );
        }

        if (quiz.getTitle() == null
                || quiz.getTitle().trim().isEmpty()) {

            throw new ValidationException(
                    "Quiz title is required."
            );
        }

        if (quiz.getTitle().trim().length() > 150) {
            throw new ValidationException(
                    "Quiz title cannot exceed 150 characters."
            );
        }

        if (quiz.getDescription() != null
                && quiz.getDescription().length() > 2000) {

            throw new ValidationException(
                    "Quiz description cannot exceed 2000 characters."
            );
        }

        if (!isValidMode(quiz.getMode())) {
            throw new ValidationException(
                    "Invalid quiz mode."
            );
        }

        if (!isValidDifficulty(quiz.getDifficulty())) {
            throw new ValidationException(
                    "Invalid quiz difficulty."
            );
        }

        if (quiz.getQuestionCount() <= 0
                || quiz.getQuestionCount() > 100) {

            throw new ValidationException(
                    "Question count must be between 1 and 100."
            );
        }
    }

    private boolean isValidMode(String mode) {

        if (mode == null) {
            return false;
        }

        return mode.equals(Constants.MODE_DOCUMENT)
                || mode.equals(Constants.MODE_CATEGORY)
                || mode.equals(Constants.MODE_PRACTICE)
                || mode.equals(Constants.MODE_LEVEL);
    }

    private boolean isValidDifficulty(String difficulty) {

        if (difficulty == null) {
            return false;
        }

        return difficulty.equals(Constants.DIFFICULTY_EASY)
                || difficulty.equals(Constants.DIFFICULTY_MEDIUM)
                || difficulty.equals(Constants.DIFFICULTY_HARD);
    }
}
