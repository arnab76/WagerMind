package com.wagermind.model;

import java.sql.Timestamp;

public class QuizAttempt {

    private int attemptId;
    private int userId;
    private int quizId;
    private Timestamp startedAt;
    private Timestamp completedAt;
    private String status;

    public QuizAttempt() {
    }

    public QuizAttempt(int attemptId, int userId, int quizId,
                       Timestamp startedAt, Timestamp completedAt,
                       String status) {
        this.attemptId = attemptId;
        this.userId = userId;
        this.quizId = quizId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.status = status;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public Timestamp getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Timestamp startedAt) {
        this.startedAt = startedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}