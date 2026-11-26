package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.PlayerLevel;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlayerLevelDAO {

    /**
     * Creates the initial level record for a user.
     *
     * @param userId user ID
     * @return generated player level ID
     */
    public int create(int userId) {

        String sql = """
                INSERT INTO player_levels
                    (user_id, current_level, experience_points, updated_at)
                VALUES (?, 1, 0, CURRENT_TIMESTAMP)
                ON CONFLICT (user_id) DO NOTHING
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, userId);
            statement.executeUpdate();

            try (PreparedStatement selectStatement =
                         connection.prepareStatement(
                                 "SELECT player_level_id FROM player_levels WHERE user_id = ?")) {

                selectStatement.setInt(1, userId);

                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getInt("player_level_id");
                    }
                }
            }

            throw new DatabaseException(
                    "Could not create or retrieve player level record.");

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error creating player level record.", e);
        }
    }

    /**
     * Finds a player's level record by user ID.
     *
     * @param userId user ID
     * @return PlayerLevel or null if not found
     */
    public PlayerLevel findByUserId(int userId) {

        String sql = """
                SELECT player_level_id, user_id, current_level,
                       experience_points, updated_at
                FROM player_levels
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPlayerLevel(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving player level.", e);
        }
    }

    /**
     * Retrieves all player level records.
     *
     * @return list of player levels
     */
    public List<PlayerLevel> findAll() {

        String sql = """
                SELECT player_level_id, user_id, current_level,
                       experience_points, updated_at
                FROM player_levels
                ORDER BY current_level DESC, experience_points DESC
                """;

        List<PlayerLevel> levels = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                levels.add(mapPlayerLevel(resultSet));
            }

            return levels;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error retrieving player levels.", e);
        }
    }

    /**
     * Updates a player's level and experience points.
     *
     * @param playerLevel updated player level
     * @return true if updated
     */
    public boolean update(PlayerLevel playerLevel) {

        String sql = """
                UPDATE player_levels
                SET current_level = ?,
                    experience_points = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playerLevel.getCurrentLevel());
            statement.setInt(2, playerLevel.getExperiencePoints());
            statement.setInt(3, playerLevel.getUserId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error updating player level.", e);
        }
    }

    /**
     * Adds experience points to a player.
     *
     * @param userId user ID
     * @param points XP to add
     * @return true if updated
     */
    public boolean addExperiencePoints(int userId, int points) {

        if (points <= 0) {
            throw new IllegalArgumentException(
                    "Experience points must be greater than zero.");
        }

        String sql = """
                UPDATE player_levels
                SET experience_points = experience_points + ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, points);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error adding experience points.", e);
        }
    }

    /**
     * Updates the current level for a player.
     *
     * @param userId user ID
     * @param level new level
     * @return true if updated
     */
    public boolean updateLevel(int userId, int level) {

        if (level < 1) {
            throw new IllegalArgumentException(
                    "Player level must be at least 1.");
        }

        String sql = """
                UPDATE player_levels
                SET current_level = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, level);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error updating player level.", e);
        }
    }

    /**
     * Deletes a player's level record.
     *
     * @param userId user ID
     * @return true if deleted
     */
    public boolean deleteByUserId(int userId) {

        String sql = """
                DELETE FROM player_levels
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error deleting player level.", e);
        }
    }

    /**
     * Maps a database row to a PlayerLevel object.
     */
    private PlayerLevel mapPlayerLevel(ResultSet resultSet)
            throws SQLException {

        PlayerLevel playerLevel = new PlayerLevel();

        playerLevel.setPlayerLevelId(
                resultSet.getInt("player_level_id"));
        playerLevel.setUserId(resultSet.getInt("user_id"));
        playerLevel.setCurrentLevel(
                resultSet.getInt("current_level"));
        playerLevel.setExperiencePoints(
                resultSet.getInt("experience_points"));
        playerLevel.setUpdatedAt(
                resultSet.getTimestamp("updated_at"));

        return playerLevel;
    }
}