package com.emergency.system.controller;

import com.emergency.system.model.dto.UserDTO;
import com.emergency.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de Usuarios.
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024-11-26
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "API para gestión de usuarios")
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        log.info("GET /api/v1/users/{}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Obtener usuario por username")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        log.info("GET /api/v1/users/username/{}", username);
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    @GetMapping("/active")
    @Operation(summary = "Listar usuarios activos")
    public ResponseEntity<List<UserDTO>> getActiveUsers() {
        log.info("GET /api/v1/users/active");
        return ResponseEntity.ok(userService.getActiveUsers());
    }

    @GetMapping("/role/{roleId}")
    @Operation(summary = "Listar usuarios por rol")
    public ResponseEntity<List<UserDTO>> getUsersByRole(@PathVariable Long roleId) {
        log.info("GET /api/v1/users/role/{}", roleId);
        return ResponseEntity.ok(userService.getUsersByRole(roleId));
    }
}
