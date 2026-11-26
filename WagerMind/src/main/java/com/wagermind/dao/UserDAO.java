package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.User;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class UserDAO {

    private static final String INSERT_USER =
            "INSERT INTO users (username, email, password_hash, role, status) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String FIND_BY_EMAIL =
            "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";

    private static final String FIND_BY_USERNAME =
            "SELECT * FROM users WHERE LOWER(username) = LOWER(?)";

    private static final String FIND_BY_ID =
            "SELECT * FROM users WHERE user_id = ?";

    private static final String CHECK_EMAIL =
            "SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(?)";

    private static final String CHECK_USERNAME =
            "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)";

    private static final String FIND_ALL =
            "SELECT * FROM users ORDER BY created_at DESC";

    // Register a new user
    public User createUser(User user) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            statement.setString(5, user.getStatus());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException("User registration failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "User ID could not be generated.");
                }
            }

            return user;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to register user.", e);
        }
    }

    // Find user using email
    public User findByEmail(String email) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_EMAIL)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find user by email.", e);
        }
    }

    // Find user using username
    public User findByUsername(String username) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_USERNAME)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find user by username.", e);
        }
    }

    // Find user using ID
    public User findById(int userId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find user by ID.", e);
        }
    }

    // Check whether email already exists
    public boolean emailExists(String email) {

        return exists(CHECK_EMAIL, email);
    }

    // Check whether username already exists
    public boolean usernameExists(String username) {

        return exists(CHECK_USERNAME, username);
    }

    private boolean exists(String sql, String value) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, value);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }

            return false;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to check existing user data.", e);
        }
    }

    // Retrieve all users
    public List<User> findAll() {

        List<User> users = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }

            return users;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve users.", e);
        }
    }

    // Convert database row into User object
    private User mapUser(ResultSet resultSet) throws SQLException {

        User user = new User();

        user.setUserId(resultSet.getInt("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setEmail(resultSet.getString("email"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setRole(resultSet.getString("role"));
        user.setStatus(resultSet.getString("status"));
        user.setCreatedAt(resultSet.getTimestamp("created_at"));
        user.setUpdatedAt(resultSet.getTimestamp("updated_at"));

        return user;
    }
}