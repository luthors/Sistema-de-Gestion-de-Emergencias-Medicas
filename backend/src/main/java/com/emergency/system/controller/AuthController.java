package com.emergency.system.controller;

import com.emergency.system.model.dto.LoginRequest;
import com.emergency.system.model.dto.LoginResponse;
import com.emergency.system.model.dto.RefreshTokenRequest;
import com.emergency.system.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para autenticación.
 * 
 * <p>
 * Proporciona endpoints para:
 * - Login de usuarios
 * - Refresh de tokens JWT
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "API para autenticación de usuarios")
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint de login.
     * 
     * @param loginRequest Credenciales de login
     * @return LoginResponse con tokens JWT y datos del usuario
     */
    @PostMapping("/login")
    @Operation(summary = "Login de usuario", description = "Autentica un usuario con username/email y contraseña, retorna tokens JWT")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("POST /api/v1/auth/login - User: {}", loginRequest.getUsernameOrEmail());
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para refresh token.
     * 
     * @param refreshTokenRequest Refresh token
     * @return LoginResponse con nuevo access token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Genera un nuevo access token usando un refresh token válido")
    public ResponseEntity<LoginResponse> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        log.info("POST /api/v1/auth/refresh");
        LoginResponse response = authService.refreshToken(refreshTokenRequest.getRefreshToken());
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de logout (opcional - para invalidar tokens en el cliente).
     * 
     * @return Mensaje de confirmación
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout de usuario", description = "Endpoint para logout (el cliente debe eliminar los tokens)")
    public ResponseEntity<String> logout() {
        log.info("POST /api/v1/auth/logout");
        // En una implementación JWT stateless, el logout se maneja en el cliente
        // eliminando los tokens. Opcionalmente se puede implementar una blacklist de
        // tokens.
        return ResponseEntity.ok("Logout exitoso");
    }
}
