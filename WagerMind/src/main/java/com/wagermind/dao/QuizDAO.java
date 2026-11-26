package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.Quiz;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {

    private static final String INSERT =
            "INSERT INTO quizzes " +
            "(user_id, document_id, category_id, topic_id, title, " +
            "quiz_mode, difficulty, question_count) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID =
            "SELECT * FROM quizzes WHERE quiz_id = ?";

    private static final String FIND_BY_USER =
            "SELECT * FROM quizzes WHERE user_id = ? " +
            "ORDER BY created_at DESC";

    private static final String FIND_ALL =
            "SELECT * FROM quizzes ORDER BY created_at DESC";

    private static final String UPDATE =
            "UPDATE quizzes SET title = ?, " +
            "difficulty = ?, question_count = ? WHERE quiz_id = ?";

    private static final String DELETE =
            "DELETE FROM quizzes WHERE quiz_id = ?";

    private static final String CHECK_OWNERSHIP =
            "SELECT COUNT(*) FROM quizzes " +
            "WHERE quiz_id = ? AND user_id = ?";

    public Quiz create(Quiz quiz) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, quiz.getUserId());

            setNullableInteger(statement, 2, quiz.getDocumentId());
            setNullableInteger(statement, 3, quiz.getCategoryId());
            setNullableInteger(statement, 4, quiz.getTopicId());

            statement.setString(5, quiz.getTitle());
            statement.setString(6, quiz.getMode());
            statement.setString(7, quiz.getDifficulty());
            statement.setInt(8, quiz.getQuestionCount());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Quiz creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    quiz.setQuizId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "Quiz ID could not be generated.");
                }
            }

            return quiz;

        } catch (SQLException e) {
            throw new DatabaseException("Unable to create quiz.", e);
        }
    }

    public Quiz findById(int quizId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapQuiz(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Unable to find quiz.", e);
        }
    }

    public List<Quiz> findByUserId(int userId) {

        List<Quiz> quizzes = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_USER)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    quizzes.add(mapQuiz(resultSet));
                }
            }

            return quizzes;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve user quizzes.", e);
        }
    }

    public List<Quiz> findAll() {

        List<Quiz> quizzes = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                quizzes.add(mapQuiz(resultSet));
            }

            return quizzes;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve quizzes.", e);
        }
    }

    public boolean update(Quiz quiz) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            statement.setString(1, quiz.getTitle());
            statement.setString(2, quiz.getDifficulty());
            statement.setInt(3, quiz.getQuestionCount());
            statement.setInt(4, quiz.getQuizId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Unable to update quiz.", e);
        }
    }

    public boolean delete(int quizId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, quizId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Unable to delete quiz.", e);
        }
    }

    public boolean belongsToUser(int quizId, int userId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(CHECK_OWNERSHIP)) {

            statement.setInt(1, quizId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to verify quiz ownership.", e);
        }
    }

    private void setNullableInteger(
            PreparedStatement statement,
            int parameterIndex,
            Integer value) throws SQLException {

        if (value == null) {
            statement.setNull(parameterIndex, java.sql.Types.INTEGER);
        } else {
            statement.setInt(parameterIndex, value);
        }
    }

    private Quiz mapQuiz(ResultSet resultSet) throws SQLException {

        Quiz quiz = new Quiz();

        quiz.setQuizId(resultSet.getInt("quiz_id"));
        quiz.setUserId(resultSet.getInt("user_id"));

        int documentId = resultSet.getInt("document_id");
        quiz.setDocumentId(
                resultSet.wasNull() ? null : documentId);

        int categoryId = resultSet.getInt("category_id");
        quiz.setCategoryId(
                resultSet.wasNull() ? null : categoryId);

        int topicId = resultSet.getInt("topic_id");
        quiz.setTopicId(
                resultSet.wasNull() ? null : topicId);

        quiz.setTitle(resultSet.getString("title"));
        quiz.setMode(resultSet.getString("quiz_mode"));
        quiz.setDifficulty(resultSet.getString("difficulty"));
        quiz.setQuestionCount(resultSet.getInt("question_count"));
        quiz.setCreatedAt(resultSet.getTimestamp("created_at"));

        return quiz;
    }
}