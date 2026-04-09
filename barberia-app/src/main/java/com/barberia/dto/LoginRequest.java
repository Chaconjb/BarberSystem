package com.barberia.dto;

public class LoginRequest {
    private String username;
    private String password;
    private Long barbershopId;

    public LoginRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Long getBarbershopId() { return barbershopId; }
    public void setBarbershopId(Long barbershopId) { this.barbershopId = barbershopId; }
}
