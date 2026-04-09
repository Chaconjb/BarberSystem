package com.barberia.controller;

import com.barberia.config.TenantContext;
import com.barberia.dto.LoginRequest;
import com.barberia.dto.LoginResponse;
import com.barberia.dto.UserDTO;
import com.barberia.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String ua = httpRequest.getHeader("User-Agent");
        LoginResponse response = authService.authenticate(request, ip, ua);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // JWT es stateless; el cliente descarta el token
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me() {
        Long userId = TenantContext.getUserId();
        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }
}
