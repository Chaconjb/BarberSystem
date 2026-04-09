package com.barberia.service;

import com.barberia.config.JwtConfig;
import com.barberia.dto.LoginRequest;
import com.barberia.dto.LoginResponse;
import com.barberia.dto.UserDTO;
import com.barberia.entity.Barbershop;
import com.barberia.entity.User;
import com.barberia.exception.AuthenticationException;
import com.barberia.repository.BarbershopRepository;
import com.barberia.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BarbershopRepository barbershopRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository,
                       BarbershopRepository barbershopRepository,
                       PasswordEncoder passwordEncoder,
                       JwtConfig jwtConfig,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.barbershopRepository = barbershopRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtConfig = jwtConfig;
        this.auditService = auditService;
    }
    @Transactional
    public LoginResponse authenticate(LoginRequest request, String ipAddress, String userAgent) {
        // Buscar usuario activo — si barbershopId no viene, buscar por username solo
        User user;
        if (request.getBarbershopId() != null) {
            user = userRepository
                    .findByUsernameAndBarbershopIdAndIsActive(request.getUsername(), request.getBarbershopId(), true)
                    .orElseThrow(() -> new AuthenticationException("Credenciales inválidas"));
        } else {
            user = userRepository.findByUsername(request.getUsername())
                    .filter(u -> Boolean.TRUE.equals(u.getIsActive()))
                    .orElseThrow(() -> new AuthenticationException("Credenciales inválidas"));
        }

        // Verificar contraseña
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            auditService.log(user.getBarbershopId(), user.getId(), "LOGIN_FAILED",
                    "USER", user.getId(), ipAddress, userAgent, false, "Contraseña incorrecta");
            throw new AuthenticationException("Credenciales inválidas");
        }

        // Verificar barbería activa
        Barbershop barbershop = barbershopRepository.findById(user.getBarbershopId())
                .orElseThrow(() -> new AuthenticationException("Credenciales inválidas"));
        if (!Boolean.TRUE.equals(barbershop.getIsActive())) {
            throw new AuthenticationException("Credenciales inválidas");
        }

        // Generar token JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("role", user.getRole().name());
        claims.put("barbershopId", user.getBarbershopId());
        String token = jwtConfig.generateToken(claims, user.getUsername());

        // Actualizar lastLogin
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        auditService.log(user.getBarbershopId(), user.getId(), "LOGIN_SUCCESS",
                "USER", user.getId(), ipAddress, userAgent, true, null);

        UserDTO dto = toDTO(user);
        return new LoginResponse(token, dto);
    }

    public UserDTO getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("Usuario no encontrado"));
        return toDTO(user);
    }

    private UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(), user.getBarbershopId(), user.getUsername(),
                user.getEmail(), user.getRole(), user.getEmployeeId(),
                user.getIsActive(), user.getCreatedAt(), user.getLastLogin()
        );
    }
}
