package com.feedback.model;

import java.sql.Timestamp;

public class FeedbackForm {
    private int formId;
    private String title;
    private String courseCode;
    private String department;
    private String semester;
    private String description;
    private String formLink;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public FeedbackForm() {
    }

    public FeedbackForm(int formId, String title, String courseCode, String department,
                        String semester, String description, String status) {
        this.formId = formId;
        this.title = title;
        this.courseCode = courseCode;
        this.department = department;
        this.semester = semester;
        this.description = description;
        this.status = status;
    }

    public int getFormId() {
        return formId;
    }

    public void setFormId(int formId) {
        this.formId = formId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFormLink() {
        return formLink;
    }

    public void setFormLink(String formLink) {
        this.formLink = formLink;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return formId + " - " + title + " (" + courseCode + ")";
    }
}
