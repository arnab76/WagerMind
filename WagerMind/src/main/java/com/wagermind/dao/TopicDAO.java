package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.Topic;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TopicDAO {

    private static final String FIND_ALL =
            "SELECT * FROM topics ORDER BY topic_name ASC";

    private static final String FIND_BY_ID =
            "SELECT * FROM topics WHERE topic_id = ?";

    private static final String FIND_BY_CATEGORY =
            "SELECT * FROM topics WHERE category_id = ? " +
            "ORDER BY topic_name ASC";

    private static final String INSERT =
            "INSERT INTO topics (category_id, topic_name, description) " +
            "VALUES (?, ?, ?)";

    private static final String UPDATE =
            "UPDATE topics SET category_id = ?, topic_name = ?, " +
            "description = ? WHERE topic_id = ?";

    private static final String DELETE =
            "DELETE FROM topics WHERE topic_id = ?";

    public List<Topic> findAll() {

        List<Topic> topics = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                topics.add(mapTopic(resultSet));
            }

            return topics;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve topics.", e);
        }
    }

    public Topic findById(int topicId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, topicId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapTopic(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find topic.", e);
        }
    }

    public List<Topic> findByCategoryId(int categoryId) {

        List<Topic> topics = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_CATEGORY)) {

            statement.setInt(1, categoryId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    topics.add(mapTopic(resultSet));
                }
            }

            return topics;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve category topics.", e);
        }
    }

    public Topic create(Topic topic) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, topic.getCategoryId());
            statement.setString(2, topic.getTopicName());
            statement.setString(3, topic.getDescription());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Topic creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    topic.setTopicId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "Topic ID could not be generated.");
                }
            }

            return topic;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to create topic.", e);
        }
    }

    public boolean update(Topic topic) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            statement.setInt(1, topic.getCategoryId());
            statement.setString(2, topic.getTopicName());
            statement.setString(3, topic.getDescription());
            statement.setInt(4, topic.getTopicId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update topic.", e);
        }
    }

    public boolean delete(int topicId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, topicId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to delete topic.", e);
        }
    }

    private Topic mapTopic(ResultSet resultSet)
            throws SQLException {

        Topic topic = new Topic();

        topic.setTopicId(resultSet.getInt("topic_id"));
        topic.setCategoryId(resultSet.getInt("category_id"));
        topic.setTopicName(resultSet.getString("topic_name"));
        topic.setDescription(resultSet.getString("description"));

        return topic;
    }
}