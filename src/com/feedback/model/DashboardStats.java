package com.feedback.model;

public class DashboardStats {
    private int totalForms;
    private int activeForms;
    private int totalQuestions;
    private int totalResponses;
    private double averageRating;

    public int getTotalForms() {
        return totalForms;
    }

    public void setTotalForms(int totalForms) {
        this.totalForms = totalForms;
    }

    public int getActiveForms() {
        return activeForms;
    }

    public void setActiveForms(int activeForms) {
        this.activeForms = activeForms;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getTotalResponses() {
        return totalResponses;
    }

    public void setTotalResponses(int totalResponses) {
        this.totalResponses = totalResponses;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }
}
