package com.wagermind.model;

import java.sql.Timestamp;

public class Topic {

    private int topicId;
    private int categoryId;
    private String topicName;
    private String description;
    private Timestamp createdAt;

    public Topic() {
    }

    public Topic(int topicId, int categoryId, String topicName,
                 String description, Timestamp createdAt) {
        this.topicId = topicId;
        this.categoryId = categoryId;
        this.topicName = topicName;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}