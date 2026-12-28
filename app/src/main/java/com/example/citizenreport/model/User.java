package com.example.citizenreport.model;

/**
 * Model representing an application user (Citizen or Administrator).
 */
public class User {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CITIZEN = "CITIZEN";

    private long id;
    private String fullName;
    private String email;
    private String password;
    private String role;
    private String phone;

    public User() {
    }

    public User(long id, String fullName, String email, String password, String role, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
    }

    public User(String fullName, String email, String password, String role, String phone) {
        this(0, fullName, email, password, role, phone);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }
}
