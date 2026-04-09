package com.barberia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users",
    uniqueConstraints = @UniqueConstraint(
        name = "unique_username_per_shop",
        columnNames = {"barbershop_id", "username"}
    )
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "barbershop_id", nullable = false)
    private Long barbershopId;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    public enum UserRole { SUPER_ADMIN, BARBERSHOP_ADMIN, BARBER, RECEPTIONIST }

    public User() {}

    // Builder pattern
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final User u = new User();
        public Builder barbershopId(Long v) { u.barbershopId = v; return this; }
        public Builder username(String v) { u.username = v; return this; }
        public Builder passwordHash(String v) { u.passwordHash = v; return this; }
        public Builder email(String v) { u.email = v; return this; }
        public Builder role(UserRole v) { u.role = v; return this; }
        public Builder employeeId(Long v) { u.employeeId = v; return this; }
        public Builder isActive(Boolean v) { u.isActive = v; return this; }
        public User build() { return u; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBarbershopId() { return barbershopId; }
    public void setBarbershopId(Long barbershopId) { this.barbershopId = barbershopId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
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
