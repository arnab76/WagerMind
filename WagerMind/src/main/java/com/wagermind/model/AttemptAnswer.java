package com.wagermind.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class AttemptAnswer {

    private int answerId;
    private int attemptId;
    private int questionId;
    private String submittedAnswer;
    private boolean correct;
    private BigDecimal marksAwarded;
    private Timestamp answeredAt;

    public AttemptAnswer() {
    }

    public AttemptAnswer(int answerId, int attemptId, int questionId,
                         String submittedAnswer, boolean correct,
                         BigDecimal marksAwarded, Timestamp answeredAt) {

        this.answerId = answerId;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.submittedAnswer = submittedAnswer;
        this.correct = correct;
        this.marksAwarded = marksAwarded;
        this.answeredAt = answeredAt;
    }

    public int getAnswerId() {
        return answerId;
    }

    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getSubmittedAnswer() {
        return submittedAnswer;
    }

    public void setSubmittedAnswer(String submittedAnswer) {
        this.submittedAnswer = submittedAnswer;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public BigDecimal getMarksAwarded() {
        return marksAwarded;
    }

    public void setMarksAwarded(BigDecimal bigDecimal) {
        this.marksAwarded = bigDecimal;
    }

    public Timestamp getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(Timestamp answeredAt) {
        this.answeredAt = answeredAt;
    }
}