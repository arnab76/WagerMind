package com.wagermind.model;

import java.sql.Timestamp;

public class Document {

    private int documentId;
    private int userId;
    private String originalFileName;
    private String storedPath;
    private String fileType;
    private long fileSize;
    private String extractedText;
    private String processingStatus;
    private Timestamp uploadedAt;

    public Document() {
    }

    public Document(int documentId, int userId, String originalFileName,
                    String storedPath, String fileType, long fileSize,
                    String extractedText, String processingStatus,
                    Timestamp uploadedAt) {

        this.documentId = documentId;
        this.userId = userId;
        this.originalFileName = originalFileName;
        this.storedPath = storedPath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.extractedText = extractedText;
        this.processingStatus = processingStatus;
        this.uploadedAt = uploadedAt;
    }

    public int getDocumentId() {
        return documentId;
    }

    public void setDocumentId(int documentId) {
        this.documentId = documentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getStoredPath() {
        return storedPath;
    }

    public void setStoredPath(String storedPath) {
        this.storedPath = storedPath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public Timestamp getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}