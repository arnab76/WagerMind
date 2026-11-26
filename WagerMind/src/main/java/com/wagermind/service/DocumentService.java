package com.wagermind.service;

import com.wagermind.dao.DocumentDAO;
import com.wagermind.exception.ValidationException;
import com.wagermind.model.Document;
import com.wagermind.util.Constants;
import com.wagermind.util.FileUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DocumentService {

    private final DocumentDAO documentDAO;

    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList(
                    "pdf",
                    "docx",
                    "txt"
            ));

    public DocumentService() {
        this.documentDAO = new DocumentDAO();
    }

    public DocumentService(DocumentDAO documentDAO) {

        if (documentDAO == null) {
            throw new IllegalArgumentException(
                    "DocumentDAO cannot be null."
            );
        }

        this.documentDAO = documentDAO;
    }

    /**
     * Uploads a document and saves its metadata.
     */
    public Document uploadDocument(
            int userId,
            String originalFileName,
            InputStream inputStream,
            long fileSize) {

        if (userId <= 0) {
            throw new ValidationException(
                    "Invalid user ID."
            );
        }

        if (originalFileName == null
                || originalFileName.trim().isEmpty()) {

            throw new ValidationException(
                    "Please select a document."
            );
        }

        if (inputStream == null) {
            throw new ValidationException(
                    "Uploaded file is missing."
            );
        }

        if (!FileUtil.isFileSizeValid(
                fileSize,
                Constants.MAX_UPLOAD_SIZE)) {

            throw new ValidationException(
                    "File must be greater than zero and must not exceed 10 MB."
            );
        }

        String extension =
                FileUtil.getFileExtension(originalFileName);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException(
                    "Unsupported file format. Allowed formats: PDF, DOCX and TXT."
            );
        }

        Path savedPath = null;

        try {

            savedPath = FileUtil.saveUploadedFile(
                    inputStream,
                    originalFileName,
                    Constants.MAX_UPLOAD_SIZE
            );

            Document document = new Document();

            document.setUserId(userId);
            document.setOriginalFileName(
                    FileUtil.sanitizeFileName(originalFileName)
            );
            document.setStoredPath(savedPath.toString());
            document.setFileType(extension);
            document.setFileSize(fileSize);
            document.setExtractedText("");
            document.setProcessingStatus(
                    Constants.DOCUMENT_PENDING
            );

            return documentDAO.create(document);

        } catch (IOException e) {

            deleteSavedFile(savedPath);

            throw new ValidationException(
                    "Unable to save uploaded document: "
                            + e.getMessage()
            );

        } catch (RuntimeException e) {

            deleteSavedFile(savedPath);

            throw e;
        }
    }

    /**
     * Retrieves one document.
     */
    public Document getDocument(int documentId, int userId) {

        if (documentId <= 0 || userId <= 0) {
            throw new ValidationException(
                    "Invalid document or user ID."
            );
        }

        Document document = documentDAO.findById(documentId);

        if (document == null
                || document.getUserId() != userId) {

            throw new ValidationException(
                    "Document not found or access denied."
            );
        }

        return document;
    }

    /**
     * Retrieves all documents belonging to a user.
     */
    public List<Document> getUserDocuments(int userId) {

        if (userId <= 0) {
            throw new ValidationException(
                    "Invalid user ID."
            );
        }

        return documentDAO.findByUserId(userId);
    }

    /**
     * Updates extracted text and processing status.
     */
    public boolean updateProcessingStatus(
            int documentId,
            String extractedText,
            String processingStatus) {

        if (documentId <= 0) {
            throw new ValidationException(
                    "Invalid document ID."
            );
        }

        if (processingStatus == null
                || processingStatus.trim().isEmpty()) {

            throw new ValidationException(
                    "Processing status is required."
            );
        }

        return documentDAO.updateProcessingStatus(
                documentId,
                extractedText,
                processingStatus
        );
    }

    /**
     * Deletes a document and its stored file.
     */
    public boolean deleteDocument(int documentId, int userId) {

        Document document = getDocument(documentId, userId);

        boolean deleted = documentDAO.delete(documentId);

        if (deleted) {
            deleteSavedFileSafely(document.getStoredPath());
        }

        return deleted;
    }

    /**
     * Checks whether a document belongs to a user.
     */
    public boolean belongsToUser(int documentId, int userId) {

        if (documentId <= 0 || userId <= 0) {
            return false;
        }

        return documentDAO.belongsToUser(
                documentId,
                userId
        );
    }

    /**
     * Safely deletes a file after a failed database operation.
     */
    private void deleteSavedFile(Path path) {

        if (path == null) {
            return;
        }

        try {
            FileUtil.deleteFile(path.toString());
        } catch (IOException | SecurityException e) {
            System.err.println(
                    "Warning: Could not delete uploaded file: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Safely deletes a stored file.
     */
    private void deleteSavedFileSafely(String storedPath) {

        if (storedPath == null || storedPath.trim().isEmpty()) {
            return;
        }

        try {
            FileUtil.deleteFile(storedPath);
        } catch (IOException | SecurityException e) {
            System.err.println(
                    "Warning: Could not delete stored document: "
                            + e.getMessage()
            );
        }
    }
}