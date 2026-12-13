package com.skillswap.dto;

public class AuthResponse {

    private String token;
    private Long id;
    private String name;
    private String email;
    private String department;
    private String role;

    public AuthResponse(String token, Long id, String name, String email, String department, String role) {
        this.token = token;
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getRole() {
        return role;
    }
}