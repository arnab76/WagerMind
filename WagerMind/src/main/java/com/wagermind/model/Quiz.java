package com.wagermind.model;

import java.sql.Timestamp;

public class Quiz {

    private int quizId;
    private int userId;
    private Integer documentId;
    private Integer categoryId;
    private Integer topicId;
    private String title;
    private String description;
    private String mode;
    private String difficulty;
    private int questionCount;
    private Timestamp createdAt;

    public Quiz() {
    }

    public Quiz(int quizId, int userId, Integer documentId,
                Integer categoryId, Integer topicId, String title,
                String description, String mode, String difficulty,
                int questionCount, Timestamp createdAt) {

        this.quizId = quizId;
        this.userId = userId;
        this.documentId = documentId;
        this.categoryId = categoryId;
        this.topicId = topicId;
        this.title = title;
        this.description = description;
        this.mode = mode;
        this.difficulty = difficulty;
        this.questionCount = questionCount;
        this.createdAt = createdAt;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getTopicId() {
        return topicId;
    }

    public void setTopicId(Integer topicId) {
        this.topicId = topicId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}