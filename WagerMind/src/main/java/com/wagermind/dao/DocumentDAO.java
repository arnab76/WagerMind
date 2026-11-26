package com.wagermind.dao;

import com.wagermind.exception.DatabaseException;
import com.wagermind.model.Document;
import com.wagermind.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DocumentDAO {

    private static final String INSERT =
            "INSERT INTO documents " +
            "(user_id, file_name, stored_path, mime_type, " +
            "extracted_text, processing_status) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID =
            "SELECT * FROM documents WHERE document_id = ?";

    private static final String FIND_BY_USER =
            "SELECT * FROM documents WHERE user_id = ? " +
            "ORDER BY uploaded_at DESC";

    private static final String UPDATE_PROCESSING =
            "UPDATE documents SET extracted_text = ?, " +
            "processing_status = ? WHERE document_id = ?";

    private static final String DELETE =
            "DELETE FROM documents WHERE document_id = ?";

    private static final String CHECK_OWNERSHIP =
            "SELECT COUNT(*) FROM documents " +
            "WHERE document_id = ? AND user_id = ?";

    public Document create(Document document) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, document.getUserId());
            statement.setString(2, document.getOriginalFileName());
            statement.setString(3, document.getStoredPath());
            statement.setString(4, document.getFileType());
            statement.setString(5, document.getExtractedText());
            statement.setString(6, document.getProcessingStatus());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Document metadata could not be saved.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    document.setDocumentId(keys.getInt(1));
                } else {
                    throw new DatabaseException(
                            "Document ID could not be generated.");
                }
            }

            return document;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to save document metadata.", e);
        }
    }

    public Document findById(int documentId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, documentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapDocument(resultSet);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find document.", e);
        }
    }

    public List<Document> findByUserId(int userId) {

        List<Document> documents = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_USER)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    documents.add(mapDocument(resultSet));
                }
            }

            return documents;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve user documents.", e);
        }
    }

    public boolean updateProcessingStatus(
            int documentId,
            String extractedText,
            String processingStatus) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_PROCESSING)) {

            statement.setString(1, extractedText);
            statement.setString(2, processingStatus);
            statement.setInt(3, documentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update document processing status.", e);
        }
    }

    public boolean delete(int documentId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE)) {

            statement.setInt(1, documentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to delete document metadata.", e);
        }
    }

    public boolean belongsToUser(int documentId, int userId) {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(CHECK_OWNERSHIP)) {

            statement.setInt(1, documentId);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to verify document ownership.", e);
        }
    }

    private Document mapDocument(ResultSet resultSet)
            throws SQLException {

        Document document = new Document();

        document.setDocumentId(resultSet.getInt("document_id"));
        document.setUserId(resultSet.getInt("user_id"));
        document.setOriginalFileName(
                resultSet.getString("file_name"));
        document.setStoredPath(resultSet.getString("stored_path"));
        document.setFileType(resultSet.getString("mime_type"));
        document.setExtractedText(
                resultSet.getString("extracted_text"));
        document.setProcessingStatus(
                resultSet.getString("processing_status"));
        document.setUploadedAt(
                resultSet.getTimestamp("uploaded_at"));

        return document;
    }
}