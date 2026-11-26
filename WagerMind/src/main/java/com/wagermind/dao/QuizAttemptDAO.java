package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.QuizAttempt;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class QuizAttemptDAO {

    /**
     * Creates a new quiz attempt.
     *
     * @param attempt Quiz attempt details
     * @return generated attempt ID
     */
    public int create(QuizAttempt attempt) {
        String sql = """
                INSERT INTO quiz_attempts
                    (user_id, quiz_id, started_at, status)
                VALUES (?, ?, CURRENT_TIMESTAMP, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, attempt.getUserId());
            statement.setInt(2, attempt.getQuizId());
            statement.setString(3,
                    attempt.getStatus() == null ? "IN_PROGRESS" : attempt.getStatus());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Creating quiz attempt failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Creating quiz attempt failed: no generated ID returned.");

        } catch (SQLException e) {
            throw new DatabaseException("Error creating quiz attempt.", e);
        }
    }

    /**
     * Finds an attempt using its ID.
     *
     * @param attemptId attempt ID
     * @return QuizAttempt or null if not found
     */
    public QuizAttempt findById(int attemptId) {
        String sql = """
                SELECT attempt_id, user_id, quiz_id,
                       started_at, submitted_at, status
                FROM quiz_attempts
                WHERE attempt_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAttempt(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding quiz attempt.", e);
        }
    }

    /**
     * Retrieves all attempts belonging to a user.
     *
     * @param userId user ID
     * @return list of quiz attempts
     */
    public List<QuizAttempt> findByUserId(int userId) {
        String sql = """
                SELECT attempt_id, user_id, quiz_id,
                       started_at, submitted_at, status
                FROM quiz_attempts
                WHERE user_id = ?
                ORDER BY started_at DESC
                """;

        List<QuizAttempt> attempts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    attempts.add(mapAttempt(resultSet));
                }
            }

            return attempts;

        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving user attempts.", e);
        }
    }

    /**
     * Retrieves attempts for a particular quiz.
     *
     * @param quizId quiz ID
     * @return list of quiz attempts
     */
    public List<QuizAttempt> findByQuizId(int quizId) {
        String sql = """
                SELECT attempt_id, user_id, quiz_id,
                       started_at, submitted_at, status
                FROM quiz_attempts
                WHERE quiz_id = ?
                ORDER BY started_at DESC
                """;

        List<QuizAttempt> attempts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    attempts.add(mapAttempt(resultSet));
                }
            }

            return attempts;

        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving quiz attempts.", e);
        }
    }

    /**
     * Finds the active attempt for a user and quiz.
     *
     * @param userId user ID
     * @param quizId quiz ID
     * @return active attempt or null
     */
    public QuizAttempt findInProgress(int userId, int quizId) {
        String sql = """
                SELECT attempt_id, user_id, quiz_id,
                       started_at, submitted_at, status
                FROM quiz_attempts
                WHERE user_id = ?
                  AND quiz_id = ?
                  AND status = 'IN_PROGRESS'
                ORDER BY started_at DESC
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, quizId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAttempt(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error finding in-progress quiz attempt.", e);
        }
    }

    /**
     * Updates the status of an attempt.
     *
     * @param attemptId attempt ID
     * @param status new status
     * @return true if updated
     */
    public boolean updateStatus(int attemptId, String status) {
        String sql = """
                UPDATE quiz_attempts
                SET status = ?
                WHERE attempt_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, attemptId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error updating attempt status.", e);
        }
    }

    /**
     * Marks an attempt as completed.
     *
     * @param attemptId attempt ID
     * @return true if completed
     */
    public boolean completeAttempt(int attemptId) {
        String sql = """
                UPDATE quiz_attempts
                SET status = 'COMPLETED',
                    submitted_at = CURRENT_TIMESTAMP
                WHERE attempt_id = ?
                  AND status = 'IN_PROGRESS'
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error completing quiz attempt.", e);
        }
    }

    /**
     * Checks whether an attempt belongs to a particular user.
     *
     * @param attemptId attempt ID
     * @param userId user ID
     * @return true if it belongs to the user
     */
    public boolean belongsToUser(int attemptId, int userId) {
        String sql = """
                SELECT 1
                FROM quiz_attempts
                WHERE attempt_id = ?
                  AND user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error checking quiz attempt ownership.", e);
        }
    }

    /**
     * Maps a database row to a QuizAttempt object.
     */
    private QuizAttempt mapAttempt(ResultSet resultSet) throws SQLException {
        QuizAttempt attempt = new QuizAttempt();

        attempt.setAttemptId(resultSet.getInt("attempt_id"));
        attempt.setUserId(resultSet.getInt("user_id"));
        attempt.setQuizId(resultSet.getInt("quiz_id"));
        attempt.setStartedAt(resultSet.getTimestamp("started_at"));
        attempt.setCompletedAt(resultSet.getTimestamp("submitted_at"));
        attempt.setStatus(resultSet.getString("status"));

        return attempt;
    }
}