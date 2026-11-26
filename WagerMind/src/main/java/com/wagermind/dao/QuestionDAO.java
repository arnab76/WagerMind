package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.Question;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    private static final String INSERT =
            "INSERT INTO questions " +
            "(quiz_id, question_text, question_type, options_json, " +
            "answer_json, explanation, marks, review_status) " +
            "VALUES (?, ?, ?, CAST(? AS jsonb), CAST(? AS jsonb), ?, ?, ?)";

    private static final String FIND_BY_ID =
            "SELECT * FROM questions WHERE question_id = ?";

    private static final String FIND_BY_QUIZ =
            "SELECT * FROM questions WHERE quiz_id = ? " +
            "ORDER BY question_id ASC";

    private static final String UPDATE =
            "UPDATE questions SET question_text = ?, question_type = ?, " +
            "options_json = CAST(? AS jsonb), answer_json = CAST(? AS jsonb), " +
            "explanation = ?, marks = ?, review_status = ? " +
            "WHERE question_id = ?";

    private static final String DELETE =
            "DELETE FROM questions WHERE question_id = ?";

    private static final String COUNT_BY_QUIZ =
            "SELECT COUNT(*) FROM questions WHERE quiz_id = ?";

    public Question create(Question question) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, question.getQuizId());
            statement.setString(2, question.getQuestionText());
            statement.setString(3, question.getQuestionType());
            statement.setString(4, question.getOptions());
            statement.setString(5, question.getCorrectAnswer());
            statement.setString(6, question.getExplanation());
            statement.setInt(7, question.getMarks() > 0
                    ? question.getMarks() : 1);
            statement.setString(8,
                    question.getReviewStatus() == null
                            ? "PENDING"
                            : question.getReviewStatus());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Question creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    question.setQuestionId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "Question ID could not be generated.");
                }
            }

            return question;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to create question.", e);
        }
    }

    public Question findById(int questionId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, questionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapQuestion(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find question.", e);
        }
    }

    public List<Question> findByQuizId(int quizId) {

        List<Question> questions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_QUIZ)) {

            statement.setInt(1, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    questions.add(mapQuestion(resultSet));
                }
            }

            return questions;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve quiz questions.", e);
        }
    }

    public boolean update(Question question) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            statement.setString(1, question.getQuestionText());
            statement.setString(2, question.getQuestionType());
            statement.setString(3, question.getOptions());
            statement.setString(4, question.getCorrectAnswer());
            statement.setString(5, question.getExplanation());
            statement.setInt(6, question.getMarks() > 0
                    ? question.getMarks() : 1);
            statement.setString(7,
                    question.getReviewStatus() == null
                            ? "PENDING"
                            : question.getReviewStatus());
            statement.setInt(8, question.getQuestionId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update question.", e);
        }
    }

    public boolean delete(int questionId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, questionId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to delete question.", e);
        }
    }

    public int countByQuizId(int quizId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(COUNT_BY_QUIZ)) {

            statement.setInt(1, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            return 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to count quiz questions.", e);
        }
    }

    private Question mapQuestion(ResultSet resultSet)
            throws SQLException {

        Question question = new Question();

        question.setQuestionId(resultSet.getInt("question_id"));
        question.setQuizId(resultSet.getInt("quiz_id"));
        question.setQuestionText(
                resultSet.getString("question_text"));
        question.setQuestionType(
                resultSet.getString("question_type"));

        question.setOptions(
                resultSet.getString("options_json"));

        question.setCorrectAnswer(
                resultSet.getString("answer_json"));

        question.setExplanation(
                resultSet.getString("explanation"));

        question.setMarks(resultSet.getInt("marks"));

        question.setReviewStatus(
                resultSet.getString("review_status"));

        question.setCreatedAt(
                resultSet.getTimestamp("created_at"));

        return question;
    }
}