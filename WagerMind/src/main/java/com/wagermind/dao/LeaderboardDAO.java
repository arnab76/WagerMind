package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardDAO {

    /**
     * Retrieves the overall leaderboard.
     *
     * @param limit maximum number of users
     * @return leaderboard entries
     */
    public List<LeaderboardEntry> findTopPlayers(int limit) {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Leaderboard limit must be greater than zero.");
        }

        String sql = """
                SELECT
                    user_id,
                    username,
                    total_quizzes,
                    average_accuracy,
                    total_score
                FROM leaderboard
                ORDER BY average_accuracy DESC,
                         total_score DESC,
                         total_quizzes DESC,
                         username ASC
                LIMIT ?
                """;

        List<LeaderboardEntry> entries = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet resultSet = statement.executeQuery()) {
                int rank = 1;

                while (resultSet.next()) {
                    LeaderboardEntry entry = mapEntry(resultSet);
                    entry.setRank(rank++);
                    entries.add(entry);
                }
            }

            return entries;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving leaderboard.", e);
        }
    }

    /**
     * Retrieves a user's leaderboard information.
     *
     * @param userId user ID
     * @return leaderboard entry or null if user has no results
     */
    public LeaderboardEntry findByUserId(int userId) {

        String sql = """
                SELECT
                    user_id,
                    username,
                    total_quizzes,
                    average_accuracy,
                    total_score
                FROM leaderboard
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    LeaderboardEntry entry = mapEntry(resultSet);
                    entry.setRank(findUserRank(userId));
                    return entry;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving user's leaderboard entry.", e);
        }
    }

    /**
     * Calculates a user's position in the overall leaderboard.
     *
     * @param userId user ID
     * @return one-based rank, or zero if the user is not ranked
     */
    public int findUserRank(int userId) {

        String sql = """
                SELECT COUNT(*) + 1
                FROM leaderboard current_user
                JOIN leaderboard other_user
                  ON (
                       other_user.average_accuracy >
                           current_user.average_accuracy
                       OR (
                           other_user.average_accuracy =
                               current_user.average_accuracy
                           AND other_user.total_score >
                               current_user.total_score
                       )
                       OR (
                           other_user.average_accuracy =
                               current_user.average_accuracy
                           AND other_user.total_score =
                               current_user.total_score
                           AND other_user.total_quizzes >
                               current_user.total_quizzes
                       )
                  )
                WHERE current_user.user_id = ?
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
                    "Error calculating leaderboard rank.", e);
        }
    }

    /**
     * Maps a database row to a leaderboard entry.
     */
    private LeaderboardEntry mapEntry(ResultSet resultSet)
            throws SQLException {

        LeaderboardEntry entry = new LeaderboardEntry();

        entry.setUserId(resultSet.getInt("user_id"));
        entry.setUsername(resultSet.getString("username"));
        entry.setTotalQuizzes(resultSet.getInt("total_quizzes"));
        entry.setAverageAccuracy(
                resultSet.getBigDecimal("average_accuracy"));
        entry.setTotalScore(resultSet.getBigDecimal("total_score"));

        return entry;
    }

    /**
     * Simple data class for leaderboard results.
     */
    public static class LeaderboardEntry {

        private int rank;
        private int userId;
        private String username;
        private int totalQuizzes;
        private java.math.BigDecimal averageAccuracy;
        private java.math.BigDecimal totalScore;

        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public int getTotalQuizzes() {
            return totalQuizzes;
        }

        public void setTotalQuizzes(int totalQuizzes) {
            this.totalQuizzes = totalQuizzes;
        }

        public java.math.BigDecimal getAverageAccuracy() {
            return averageAccuracy;
        }

        public void setAverageAccuracy(
                java.math.BigDecimal averageAccuracy) {
            this.averageAccuracy = averageAccuracy;
        }

        public java.math.BigDecimal getTotalScore() {
            return totalScore;
        }

        public void setTotalScore(java.math.BigDecimal totalScore) {
            this.totalScore = totalScore;
        }
    }
}