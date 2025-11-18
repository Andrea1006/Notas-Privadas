package com.notasprivadas.controller;

import com.notasprivadas.dto.JwtResponse;
import com.notasprivadas.dto.LoginRequest;
import com.notasprivadas.dto.RefreshTokenRequest;
import com.notasprivadas.dto.RegisterRequest;
import com.notasprivadas.dto.UserResponse;
import com.notasprivadas.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Maneja registro de usuarios, login con JWT, renovación de tokens 
 * y consulta de perfil.
 */

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**Crea un nuevo usuario.*/
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**Autentica los usuarios y genera tokens JWT (access y refresh)
     * tambien verifica bloqueo segun el vencimiento del token.
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.loginWithJwt(request);
        return ResponseEntity.ok(response);
    }


    /**
     * Renueva el access token usando un refresh token válido.
     */
    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        JwtResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }

    
    /**
     * Obtiene la información del usuario autenticado actualmente.
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UserResponse response = authService.getCurrentUser();
        return ResponseEntity.ok(response);
    }
}
