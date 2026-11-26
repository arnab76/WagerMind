package com.wagermind.model;

import java.sql.Timestamp;

public class PlayerLevel {

    private int playerLevelId;
    private int userId;
    private int currentLevel;
    private int experiencePoints;
    private Timestamp updatedAt;

    public PlayerLevel() {
    }

    public PlayerLevel(int playerLevelId, int userId,
                       int currentLevel, int experiencePoints,
                       Timestamp updatedAt) {

        this.playerLevelId = playerLevelId;
        this.userId = userId;
        this.currentLevel = currentLevel;
        this.experiencePoints = experiencePoints;
        this.updatedAt = updatedAt;
    }

    public int getPlayerLevelId() {
        return playerLevelId;
    }

    public void setPlayerLevelId(int playerLevelId) {
        this.playerLevelId = playerLevelId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public void setExperiencePoints(int experiencePoints) {
        this.experiencePoints = experiencePoints;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}