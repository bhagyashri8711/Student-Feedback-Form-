package com.feedback.model;

public class Admin {
    private int adminId;
    private String username;
    private String fullName;
    private String role;

    public Admin() {
    }

    public Admin(int adminId, String username, String fullName, String role) {
        this.adminId = adminId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
