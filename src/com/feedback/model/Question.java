package com.feedback.model;

import java.sql.Timestamp;

public class Question {
    private int questionId;
    private int formId;
    private String formTitle; // joined display field
    private String questionText;
    private String questionType; // RATING, TEXT, YES_NO
    private int displayOrder;
    private boolean required;
    private Timestamp createdAt;

    public Question() {
    }

    public Question(int questionId, int formId, String questionText,
                    String questionType, int displayOrder, boolean required) {
        this.questionId = questionId;
        this.formId = formId;
        this.questionText = questionText;
        this.questionType = questionType;
        this.displayOrder = displayOrder;
        this.required = required;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public int getFormId() {
        return formId;
    }

    public void setFormId(int formId) {
        this.formId = formId;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public void setFormTitle(String formTitle) {
        this.formTitle = formTitle;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        String preview = questionText != null && questionText.length() > 55
                ? questionText.substring(0, 52) + "..."
                : questionText;
        return questionId + " - " + preview + " [" + questionType + "]";
    }
}
