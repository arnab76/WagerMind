package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.AttemptAnswer;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AttemptAnswerDAO {

    /**
     * Saves an answer submitted during a quiz attempt.
     *
     * @param answer submitted answer
     * @return generated answer ID
     */
    public int create(AttemptAnswer answer) {

        String sql = """
                INSERT INTO attempt_answers
                    (attempt_id, question_id, user_answer_json,
                     is_correct, marks_awarded, answered_at)
                VALUES (?, ?, CAST(? AS JSONB), ?, ?, CURRENT_TIMESTAMP)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, answer.getAttemptId());
            statement.setInt(2, answer.getQuestionId());
            statement.setString(3, answer.getSubmittedAnswer());
            statement.setBoolean(4, answer.isCorrect());
            statement.setBigDecimal(5, answer.getMarksAwarded());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("Saving submitted answer failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Saving submitted answer failed: no generated ID returned.");

        } catch (SQLException e) {
            throw new DatabaseException("Error saving submitted answer.", e);
        }
    }

    /**
     * Finds an answer using its ID.
     *
     * @param answerId answer ID
     * @return answer or null if not found
     */
    public AttemptAnswer findById(int answerId) {

        String sql = """
                SELECT answer_id, attempt_id, question_id,
                       user_answer_json, is_correct,
                       marks_awarded, answered_at
                FROM attempt_answers
                WHERE answer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, answerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAnswer(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error finding submitted answer.", e);
        }
    }

    /**
     * Retrieves all answers submitted in an attempt.
     *
     * @param attemptId attempt ID
     * @return list of submitted answers
     */
    public List<AttemptAnswer> findByAttemptId(int attemptId) {

        String sql = """
                SELECT answer_id, attempt_id, question_id,
                       user_answer_json, is_correct,
                       marks_awarded, answered_at
                FROM attempt_answers
                WHERE attempt_id = ?
                ORDER BY answer_id ASC
                """;

        List<AttemptAnswer> answers = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    answers.add(mapAnswer(resultSet));
                }
            }

            return answers;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving answers for quiz attempt.", e);
        }
    }

    /**
     * Retrieves a user's answer for a particular question
     * within a specific attempt.
     *
     * @param attemptId attempt ID
     * @param questionId question ID
     * @return answer or null if not found
     */
    public AttemptAnswer findByAttemptAndQuestion(
            int attemptId, int questionId) {

        String sql = """
                SELECT answer_id, attempt_id, question_id,
                       user_answer_json, is_correct,
                       marks_awarded, answered_at
                FROM attempt_answers
                WHERE attempt_id = ?
                  AND question_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);
            statement.setInt(2, questionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAnswer(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error finding answer for quiz question.", e);
        }
    }

    /**
     * Updates an existing submitted answer.
     *
     * @param answer updated answer
     * @return true if updated
     */
    public boolean update(AttemptAnswer answer) {

        String sql = """
                UPDATE attempt_answers
                SET user_answer_json = CAST(? AS JSONB),
                    is_correct = ?,
                    marks_awarded = ?,
                    answered_at = CURRENT_TIMESTAMP
                WHERE answer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, answer.getSubmittedAnswer());
            statement.setBoolean(2, answer.isCorrect());
            statement.setBigDecimal(3, answer.getMarksAwarded());
            statement.setInt(4, answer.getAnswerId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error updating submitted answer.", e);
        }
    }

    /**
     * Deletes an answer using its ID.
     *
     * @param answerId answer ID
     * @return true if deleted
     */
    public boolean delete(int answerId) {

        String sql = """
                DELETE FROM attempt_answers
                WHERE answer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, answerId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error deleting submitted answer.", e);
        }
    }

    /**
     * Counts answers submitted in an attempt.
     *
     * @param attemptId attempt ID
     * @return number of submitted answers
     */
    public int countByAttemptId(int attemptId) {

        String sql = """
                SELECT COUNT(*)
                FROM attempt_answers
                WHERE attempt_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            return 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error counting submitted answers.", e);
        }
    }

    /**
     * Maps a database row to an AttemptAnswer object.
     */
    private AttemptAnswer mapAnswer(ResultSet resultSet)
            throws SQLException {

        AttemptAnswer answer = new AttemptAnswer();

        answer.setAnswerId(resultSet.getInt("answer_id"));
        answer.setAttemptId(resultSet.getInt("attempt_id"));
        answer.setQuestionId(resultSet.getInt("question_id"));
        answer.setSubmittedAnswer(resultSet.getString("user_answer_json"));
        answer.setCorrect(resultSet.getBoolean("is_correct"));
        answer.setMarksAwarded(resultSet.getBigDecimal("marks_awarded"));
        answer.setAnsweredAt(resultSet.getTimestamp("answered_at"));

        return answer;
    }
}