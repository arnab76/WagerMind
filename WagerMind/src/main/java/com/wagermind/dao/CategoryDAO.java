package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.Category;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private static final String FIND_ALL =
            "SELECT * FROM categories ORDER BY category_name ASC";

    private static final String FIND_BY_ID =
            "SELECT * FROM categories WHERE category_id = ?";

    private static final String INSERT =
            "INSERT INTO categories (category_name, description) " +
            "VALUES (?, ?)";

    private static final String UPDATE =
            "UPDATE categories SET category_name = ?, description = ? " +
            "WHERE category_id = ?";

    private static final String DELETE =
            "DELETE FROM categories WHERE category_id = ?";

    public List<Category> findAll() {

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                categories.add(mapCategory(resultSet));
            }

            return categories;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve categories.", e);
        }
    }

    public Category findById(int categoryId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, categoryId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapCategory(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find category.", e);
        }
    }

    public Category create(Category category) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, category.getCategoryName());
            statement.setString(2, category.getDescription());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Category creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    category.setCategoryId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "Category ID could not be generated.");
                }
            }

            return category;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to create category.", e);
        }
    }

    public boolean update(Category category) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            statement.setString(1, category.getCategoryName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getCategoryId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update category.", e);
        }
    }

    public boolean delete(int categoryId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, categoryId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to delete category.", e);
        }
    }

    private Category mapCategory(ResultSet resultSet)
            throws SQLException {

        Category category = new Category();

        category.setCategoryId(
                resultSet.getInt("category_id"));

        category.setCategoryName(
                resultSet.getString("category_name"));

        category.setDescription(
                resultSet.getString("description"));

        return category;
    }
}