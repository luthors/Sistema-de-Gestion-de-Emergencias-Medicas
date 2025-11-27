package com.emergency.system.service;

import com.emergency.system.model.dto.LoginRequest;
import com.emergency.system.model.dto.LoginResponse;
import com.emergency.system.model.dto.UserDTO;
import com.emergency.system.repository.UserRepository;
import com.emergency.system.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Servicio de autenticación.
 * 
 * <p>
 * Maneja la lógica de autenticación, generación de tokens JWT
 * y actualización de información de login.
 * </p>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    /**
     * Autentica un usuario y genera tokens JWT.
     * 
     * @param loginRequest Credenciales de login
     * @return LoginResponse con tokens y datos del usuario
     * @throws BadCredentialsException si las credenciales son inválidas
     */
    @Transactional
    public LoginResponse login(LoginRequest loginRequest) {
        log.info("Attempting login for user: {}", loginRequest.getUsernameOrEmail());

        try {
            // Autenticar usuario
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()));

            // Obtener UserDetails
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Generar tokens
            String accessToken = jwtUtil.generateToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);

            // Actualizar información de login en la base de datos
            updateLoginInfo(userDetails.getUsername(), true);

            // Obtener información del usuario
            UserDTO userDTO = userService.getUserByUsername(userDetails.getUsername());

            log.info("Login successful for user: {}", userDetails.getUsername());

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtUtil.getExpirationInSeconds())
                    .user(userDTO)
                    .build();

        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for user: {}", loginRequest.getUsernameOrEmail());

            // Actualizar intentos fallidos
            updateLoginInfo(loginRequest.getUsernameOrEmail(), false);

            throw new BadCredentialsException("Credenciales inválidas");
        }
    }

    /**
     * Genera un nuevo access token usando un refresh token válido.
     * 
     * @param refreshToken Refresh token
     * @return LoginResponse con nuevo access token
     * @throws BadCredentialsException si el refresh token es inválido
     */
    @Transactional(readOnly = true)
    public LoginResponse refreshToken(String refreshToken) {
        log.info("Attempting to refresh token");

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BadCredentialsException("Refresh token inválido o expirado");
        }

        String username = jwtUtil.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        String newAccessToken = jwtUtil.generateToken(userDetails);
        UserDTO userDTO = userService.getUserByUsername(username);

        log.info("Token refreshed successfully for user: {}", username);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpirationInSeconds())
                .user(userDTO)
                .build();
    }

    /**
     * Actualiza la información de login del usuario.
     * 
     * @param usernameOrEmail Username o email del usuario
     * @param success         Si el login fue exitoso
     */
    private void updateLoginInfo(String usernameOrEmail, boolean success) {
        userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .ifPresent(user -> {
                    if (success) {
                        user.setLastLogin(LocalDateTime.now());
                        user.setFailedLoginAttempts(0);
                        log.debug("Updated last login for user: {}", user.getUsername());
                    } else {
                        user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                        log.debug("Incremented failed login attempts for user: {}", user.getUsername());
                    }
                    userRepository.save(user);
                });
    }
}
