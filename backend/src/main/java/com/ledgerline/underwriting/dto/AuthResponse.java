package com.ledgerline.underwriting.dto;

public class AuthResponse {
    private String token;
    private Long customerId;
    private String name;
    private String email;
    private String role;

    public AuthResponse(String token, Long customerId, String name, String email, String role) {
        this.token = token;
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() { return token; }
    public Long getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
