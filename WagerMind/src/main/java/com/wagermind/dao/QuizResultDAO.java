package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.QuizResult;
import com.wagermind.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuizResultDAO {

    private static final String RESULT_COLUMNS =
            "result_id, attempt_id, user_id, score, percentage, " +
            "correct_count, wrong_count, unanswered_count, completed_at";

    /**
     * Saves the result of a completed quiz attempt.
     *
     * @param result quiz result
     * @return generated result ID
     */
    public int create(QuizResult result) {

        String sql = """
                INSERT INTO quiz_results
                    (attempt_id, user_id, score, percentage,
                     correct_count, wrong_count, unanswered_count, completed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, result.getAttemptId());
            statement.setInt(2, result.getUserId());
            statement.setBigDecimal(3, result.getScore());
            statement.setBigDecimal(4, result.getPercentage());
            statement.setInt(5, result.getCorrectCount());
            statement.setInt(6, result.getWrongCount());
            statement.setInt(7, result.getUnansweredCount());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Saving quiz result failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Saving quiz result failed: no generated ID returned.");

        } catch (SQLException e) {
            throw new DatabaseException("Error saving quiz result.", e);
        }
    }

    /**
     * Finds a result using its result ID.
     *
     * @param resultId result ID
     * @return QuizResult or null
     */
    public QuizResult findById(int resultId) {

        String sql = "SELECT " + RESULT_COLUMNS + """
                 FROM quiz_results
                WHERE result_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resultId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResult(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding quiz result.", e);
        }
    }

    /**
     * Finds the result for a particular attempt.
     *
     * @param attemptId attempt ID
     * @return result or null
     */
    public QuizResult findByAttemptId(int attemptId) {

        String sql = "SELECT " + RESULT_COLUMNS + """
                 FROM quiz_results
                WHERE attempt_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResult(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error finding result for quiz attempt.", e);
        }
    }

    /**
     * Retrieves all quiz results belonging to a user.
     *
     * @param userId user ID
     * @return list of results
     */
    public List<QuizResult> findByUserId(int userId) {

        String sql = "SELECT " + RESULT_COLUMNS + """
                 FROM quiz_results
                WHERE user_id = ?
                ORDER BY completed_at DESC
                """;

        List<QuizResult> results = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(mapResult(resultSet));
                }
            }

            return results;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving user quiz results.", e);
        }
    }

    /**
     * Retrieves results for a particular quiz.
     *
     * @param quizId quiz ID
     * @return list of results
     */
    public List<QuizResult> findByQuizId(int quizId) {

        String sql = """
                SELECT r.result_id, r.attempt_id, r.user_id, a.quiz_id,
                       r.score, r.percentage, r.correct_count, r.wrong_count,
                       r.unanswered_count, r.completed_at
                FROM quiz_results r
                JOIN quiz_attempts a
                    ON r.attempt_id = a.attempt_id
                WHERE a.quiz_id = ?
                ORDER BY r.completed_at DESC
                """;

        List<QuizResult> results = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    QuizResult result = mapResult(resultSet);
                    result.setQuizId(resultSet.getInt("quiz_id"));
                    results.add(result);
                }
            }

            return results;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving quiz results.", e);
        }
    }

    /**
     * Returns the number of completed quiz results for a user.
     *
     * @param userId user ID
     * @return result count
     */
    public int countByUserId(int userId) {

        String sql = """
                SELECT COUNT(*)
                FROM quiz_results
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            return 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error counting user quiz results.", e);
        }
    }

    /**
     * Calculates the average percentage of a user.
     *
     * @param userId user ID
     * @return average percentage, or zero if no results exist
     */
    public BigDecimal getAverageAccuracy(int userId) {

        String sql = """
                SELECT COALESCE(AVG(percentage), 0)
                FROM quiz_results
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal(1);
                }
            }

            return BigDecimal.ZERO;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error calculating average accuracy.", e);
        }
    }

    /**
     * Checks whether a result belongs to a user.
     *
     * @param resultId result ID
     * @param userId user ID
     * @return true if owned by the user
     */
    public boolean belongsToUser(int resultId, int userId) {

        String sql = """
                SELECT 1
                FROM quiz_results
                WHERE result_id = ?
                  AND user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resultId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error checking quiz result ownership.", e);
        }
    }

    /**
     * Maps a database row to a QuizResult object.
     */
    private QuizResult mapResult(ResultSet resultSet) throws SQLException {

        QuizResult result = new QuizResult();

        result.setResultId(resultSet.getInt("result_id"));
        result.setAttemptId(resultSet.getInt("attempt_id"));
        result.setUserId(resultSet.getInt("user_id"));
        result.setScore(resultSet.getBigDecimal("score"));
        result.setPercentage(resultSet.getBigDecimal("percentage"));
        result.setCorrectCount(resultSet.getInt("correct_count"));
        result.setWrongCount(resultSet.getInt("wrong_count"));
        result.setUnansweredCount(resultSet.getInt("unanswered_count"));
        result.setCompletedAt(resultSet.getTimestamp("completed_at"));

        return result;
    }
}
