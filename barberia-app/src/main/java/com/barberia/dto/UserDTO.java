package com.barberia.dto;

import com.barberia.entity.User.UserRole;
import java.time.LocalDateTime;

public class UserDTO {
    private Long id;
    private Long barbershopId;
    private String username;
    private String email;
    private UserRole role;
    private Long employeeId;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public UserDTO() {}

    public UserDTO(Long id, Long barbershopId, String username, String email,
                   UserRole role, Long employeeId, Boolean isActive,
                   LocalDateTime createdAt, LocalDateTime lastLogin) {
        this.id = id; this.barbershopId = barbershopId; this.username = username;
        this.email = email; this.role = role; this.employeeId = employeeId;
        this.isActive = isActive; this.createdAt = createdAt; this.lastLogin = lastLogin;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBarbershopId() { return barbershopId; }
    public void setBarbershopId(Long barbershopId) { this.barbershopId = barbershopId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
