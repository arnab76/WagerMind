package com.wagermind.service;

import com.wagermind.dao.QuestionDAO;
import com.wagermind.dao.QuizDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.Question;
import com.wagermind.model.Quiz;
import com.wagermind.util.Constants;
import com.wagermind.util.JsonUtil;

import java.util.List;

public class QuestionService {

    private final QuestionDAO questionDAO;
    private final QuizDAO quizDAO;

    public QuestionService() {
        this.questionDAO = new QuestionDAO();
        this.quizDAO = new QuizDAO();
    }

    public QuestionService(
            QuestionDAO questionDAO,
            QuizDAO quizDAO) {

        if (questionDAO == null || quizDAO == null) {
            throw new IllegalArgumentException(
                    "DAOs cannot be null."
            );
        }

        this.questionDAO = questionDAO;
        this.quizDAO = quizDAO;
    }

    /**
     * Creates a question after checking quiz ownership.
     */
    public Question createQuestion(
            Question question,
            int userId) {

        validateQuestion(question);

        if (userId <= 0) {
            throw new ValidationException(
                    "Invalid user ID."
            );
        }

        Quiz quiz = quizDAO.findById(question.getQuizId());

        if (quiz == null || quiz.getUserId() != userId) {
            throw new ValidationException(
                    "Quiz not found or access denied."
            );
        }

        questionDAO.create(question);

        return question;
    }

    /**
     * Retrieves a question after checking quiz ownership.
     */
    public Question getQuestion(
            int questionId,
            int userId) {

        if (questionId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid question or user ID."
            );
        }

        Question question = questionDAO.findById(questionId);

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        Quiz quiz = quizDAO.findById(question.getQuizId());

        if (quiz == null || quiz.getUserId() != userId) {
            throw new ValidationException(
                    "Question not found or access denied."
            );
        }

        return question;
    }

    /**
     * Retrieves all questions belonging to a quiz.
     */
    public List<Question> getQuizQuestions(
            int quizId,
            int userId) {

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

        return questionDAO.findByQuizId(quizId);
    }

    /**
     * Updates a question after checking ownership.
     */
    public void updateQuestion(
            Question question,
            int userId) {

        if (question == null || question.getQuestionId() <= 0) {
            throw new ValidationException(
                    "Invalid question information."
            );
        }

        Question existingQuestion = getQuestion(
                question.getQuestionId(),
                userId
        );

        if (question.getQuizId() != existingQuestion.getQuizId()) {
            throw new ValidationException(
                    "A question cannot be moved to another quiz."
            );
        }

        validateQuestion(question);

        questionDAO.update(question);
    }

    /**
     * Deletes a question after checking ownership.
     */
    public void deleteQuestion(
            int questionId,
            int userId) {

        getQuestion(questionId, userId);

        questionDAO.delete(questionId);
    }

    /**
     * Returns the number of questions in a quiz.
     */
    public int countQuizQuestions(
            int quizId,
            int userId) {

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

        return questionDAO.countByQuizId(quizId);
    }

    /**
     * Validates question fields and JSON data.
     */
    private void validateQuestion(Question question) {

        if (question == null) {
            throw new ValidationException(
                    "Question information is required."
            );
        }

        if (question.getQuizId() <= 0) {
            throw new ValidationException(
                    "A valid quiz ID is required."
            );
        }

        if (question.getQuestionText() == null
                || question.getQuestionText().trim().isEmpty()) {

            throw new ValidationException(
                    "Question text is required."
            );
        }

        if (question.getQuestionText().length() > 5000) {
            throw new ValidationException(
                    "Question text cannot exceed 5000 characters."
            );
        }

        if (!isValidQuestionType(question.getQuestionType())) {
            throw new ValidationException(
                    "Unsupported question type."
            );
        }

        if (question.getMarks() <= 0) {
            throw new ValidationException(
                    "Question marks must be greater than zero."
            );
        }

        if (question.getOptions() != null
                && !question.getOptions().trim().isEmpty()
                && !JsonUtil.isValidJson(question.getOptions())) {

            throw new ValidationException(
                    "Question options must contain valid JSON."
            );
        }

        if (question.getCorrectAnswer() == null
                || question.getCorrectAnswer().trim().isEmpty()
                || !JsonUtil.isValidJson(question.getCorrectAnswer())) {

            throw new ValidationException(
                    "Correct answer must contain valid JSON."
            );
        }
    }

    /**
     * Checks all supported question types.
     */
    private boolean isValidQuestionType(String type) {

        if (type == null) {
            return false;
        }

        return type.equals(Constants.QUESTION_MCQ)
                || type.equals(Constants.QUESTION_MULTIPLE_RESPONSE)
                || type.equals(Constants.QUESTION_TRUE_FALSE)
                || type.equals(Constants.QUESTION_FILL_BLANK)
                || type.equals(Constants.QUESTION_MATCHING)
                || type.equals(Constants.QUESTION_ORDERING)
                || type.equals(Constants.QUESTION_HOTSPOT)
                || type.equals(Constants.QUESTION_NUMERICAL);
    }
}