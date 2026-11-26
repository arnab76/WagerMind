package com.wagermind.service;

import com.wagermind.dao.QuizAttemptDAO;
import com.wagermind.dao.QuizResultDAO;
//import com.wagermind.model.QuizAttempt;
import com.wagermind.model.QuizResult;

import java.util.List;

public class QuizResultService {

    private final QuizResultDAO quizResultDAO;
   // private final QuizAttemptDAO quizAttemptDAO;

    public QuizResultService() {
        this.quizResultDAO = new QuizResultDAO();
        //this.quizAttemptDAO = new QuizAttemptDAO();
    }

    public QuizResultService(
            QuizResultDAO quizResultDAO,
            QuizAttemptDAO quizAttemptDAO) {

        this.quizResultDAO = quizResultDAO;
       // this.quizAttemptDAO = quizAttemptDAO;
    }

    /**
     * Retrieves a result by its ID.
     */
    public QuizResult getResult(int resultId) {

        if (resultId <= 0) {
            throw new IllegalArgumentException("Invalid result ID.");
        }

        QuizResult result = quizResultDAO.findById(resultId);

        if (result == null) {
            throw new IllegalArgumentException("Quiz result not found.");
        }

        return result;
    }

    /**
     * Retrieves the result belonging to a particular attempt.
     */
    public QuizResult getResultByAttemptId(int attemptId) {

        if (attemptId <= 0) {
            throw new IllegalArgumentException("Invalid attempt ID.");
        }

        return quizResultDAO.findByAttemptId(attemptId);
    }

    /**
     * Retrieves all results belonging to a user.
     */
    public List<QuizResult> getUserResults(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return quizResultDAO.findByUserId(userId);
    }

    /**
     * Retrieves results for a particular quiz.
     */
    public List<QuizResult> getQuizResults(int quizId) {

        if (quizId <= 0) {
            throw new IllegalArgumentException("Invalid quiz ID.");
        }

        return quizResultDAO.findByQuizId(quizId);
    }

    /**
     * Checks whether a result belongs to a user.
     */
    public boolean belongsToUser(int resultId, int userId) {

        if (resultId <= 0 || userId <= 0) {
            return false;
        }

        QuizResult result = quizResultDAO.findById(resultId);

        return result != null && result.getUserId() == userId;
    }

    /**
     * Checks whether an attempt has already produced a result.
     */
    public boolean hasResult(int attemptId) {

        if (attemptId <= 0) {
            return false;
        }

        return quizResultDAO.findByAttemptId(attemptId) != null;
    }
}