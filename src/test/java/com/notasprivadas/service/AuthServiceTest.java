package com.notasprivadas.service;

import com.notasprivadas.dto.JwtResponse;
import com.notasprivadas.dto.LoginRequest;
import com.notasprivadas.dto.RegisterRequest;
import com.notasprivadas.dto.UserResponse;
import com.notasprivadas.exception.AccountLockedException;
import com.notasprivadas.exception.DuplicateResourceException;
import com.notasprivadas.model.User;
import com.notasprivadas.repository.UserRepository;
import com.notasprivadas.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 * Tests cover registration, login, lockout, and token refresh functionality.
 * 
 * Requirements tested: 1.1, 1.2, 1.4, 1.5, 2.1, 2.5, 3.2, 3.7
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private LoginAttemptService loginAttemptService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Set the access token expiration value (1 hour in milliseconds)
        ReflectionTestUtils.setField(authService, "accessTokenExpiration", 3600000L);

        // Setup test data
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("StrongPass123");
        registerRequest.setAdmin(false);

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("StrongPass123");

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword("$2a$12$hashedPassword");
        testUser.setRoles(Set.of("ROLE_USER"));
    }

    /**
     * Test: registro exitoso con password hasheado
     * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 7.1, 7.2, 7.3
     */
    @Test
    void testRegister_Success_WithHashedPassword() {
        // Arrange
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("$2a$12$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        UserResponse response = authService.register(registerRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getRoles()).contains("ROLE_USER");
        
        // Verify password was hashed
        verify(passwordEncoder).encode(registerRequest.getPassword());
        
        // Verify user was saved with hashed password
        verify(userRepository).save(argThat(user -> 
            user.getEmail().equals("test@example.com") &&
            user.getPassword().equals("$2a$12$hashedPassword") &&
            user.getRoles().contains("ROLE_USER")
        ));
    }

    /**
     * Test: registro con rol ADMIN
     * Requirements: 1.5
     */
    @Test
    void testRegister_Success_WithAdminRole() {
        // Arrange
        registerRequest.setAdmin(true);
        User adminUser = new User();
        adminUser.setId(1L);
        adminUser.setEmail("admin@example.com");
        adminUser.setPassword("$2a$12$hashedPassword");
        adminUser.setRoles(Set.of("ROLE_ADMIN", "ROLE_USER"));

        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("$2a$12$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);

        // Act
        UserResponse response = authService.register(registerRequest);

        // Assert
        assertThat(response).isNotNull();
        
        // Verify user was saved with both ADMIN and USER roles
        verify(userRepository).save(argThat(user -> 
            user.getRoles().contains("ROLE_ADMIN") &&
            user.getRoles().contains("ROLE_USER")
        ));
    }

    /**
     * Test: registro falla con email duplicado
     * Requirements: 1.4
     */
    @Test
    void testRegister_Fails_WithDuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.register(registerRequest))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("Email already registered");

        // Verify password was never encoded and user was never saved
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * Test: login exitoso genera tokens JWT
     * Requirements: 2.1, 3.1, 3.2, 3.4
     */
    @Test
    void testLoginWithJwt_Success_GeneratesTokens() {
        // Arrange
        when(loginAttemptService.isBlocked(loginRequest.getEmail())).thenReturn(false);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(loginRequest.getPassword(), testUser.getPassword())).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(testUser)).thenReturn("access-token-123");
        when(jwtTokenProvider.generateRefreshToken(testUser)).thenReturn("refresh-token-456");

        // Act
        JwtResponse response = authService.loginWithJwt(loginRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token-123");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token-456");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(3600L); // 1 hour in seconds

        // Verify lockout was checked
        verify(loginAttemptService).isBlocked(loginRequest.getEmail());
        
        // Verify credentials were validated
        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), testUser.getPassword());
        
        // Verify tokens were generated
        verify(jwtTokenProvider).generateAccessToken(testUser);
        verify(jwtTokenProvider).generateRefreshToken(testUser);
        
        // Verify failed attempts were reset
        verify(loginAttemptService).resetAttempts(loginRequest.getEmail());
    }

    /**
     * Test: login falla con credenciales incorrectas
     * Requirements: 2.1, 2.5
     */
    @Test
    void testLoginWithJwt_Fails_WithInvalidCredentials() {
        // Arrange
        when(loginAttemptService.isBlocked(loginRequest.getEmail())).thenReturn(false);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(loginRequest.getPassword(), testUser.getPassword())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.loginWithJwt(loginRequest))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessageContaining("Invalid email or password");

        // Verify failed attempt was recorded
        verify(loginAttemptService).recordFailedAttempt(loginRequest.getEmail());
        
        // Verify tokens were never generated
        verify(jwtTokenProvider, never()).generateAccessToken(any());
        verify(jwtTokenProvider, never()).generateRefreshToken(any());
        
        // Verify attempts were never reset
        verify(loginAttemptService, never()).resetAttempts(anyString());
    }

    /**
     * Test: login falla cuando usuario no existe
     * Requirements: 2.1, 2.5
     */
    @Test
    void testLoginWithJwt_Fails_WithNonExistentUser() {
        // Arrange
        when(loginAttemptService.isBlocked(loginRequest.getEmail())).thenReturn(false);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authService.loginWithJwt(loginRequest))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessageContaining("Invalid email or password");

        // Verify failed attempt was recorded
        verify(loginAttemptService).recordFailedAttempt(loginRequest.getEmail());
        
        // Verify password was never checked (timing attack protection)
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    /**
     * Test: login bloqueado tras 5 intentos fallidos
     * Requirements: 2.5, 2.6, 2.7, 8.1, 8.2
     */
    @Test
    void testLoginWithJwt_Blocked_After5FailedAttempts() {
        // Arrange
        when(loginAttemptService.isBlocked(loginRequest.getEmail())).thenReturn(true);
        when(loginAttemptService.getRemainingLockoutTime(loginRequest.getEmail())).thenReturn(900L); // 15 minutes

        // Act & Assert
        assertThatThrownBy(() -> authService.loginWithJwt(loginRequest))
            .isInstanceOf(AccountLockedException.class)
            .hasMessageContaining("Account is temporarily locked")
            .hasMessageContaining("900 seconds");

        // Verify lockout was checked first
        verify(loginAttemptService).isBlocked(loginRequest.getEmail());
        verify(loginAttemptService).getRemainingLockoutTime(loginRequest.getEmail());
        
        // Verify credentials were never checked (account is locked)
        verify(userRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        
        // Verify no tokens were generated
        verify(jwtTokenProvider, never()).generateAccessToken(any());
        verify(jwtTokenProvider, never()).generateRefreshToken(any());
    }

    /**
     * Test: refresh token genera nuevo access token
     * Requirements: 3.5, 3.6, 3.7
     */
    @Test
    void testRefreshToken_Success_GeneratesNewAccessToken() {
        // Arrange
        String refreshToken = "valid-refresh-token";
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(jwtTokenProvider.generateAccessToken(testUser)).thenReturn("new-access-token-789");

        // Act
        JwtResponse response = authService.refreshToken(refreshToken);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("new-access-token-789");
        assertThat(response.getRefreshToken()).isEqualTo(refreshToken); // Same refresh token
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(3600L);

        // Verify token was validated
        verify(jwtTokenProvider).validateToken(refreshToken);
        
        // Verify user was retrieved
        verify(jwtTokenProvider).getUserIdFromToken(refreshToken);
        verify(userRepository).findById(1L);
        
        // Verify new access token was generated
        verify(jwtTokenProvider).generateAccessToken(testUser);
        
        // Verify refresh token was NOT regenerated
        verify(jwtTokenProvider, never()).generateRefreshToken(any());
    }

    /**
     * Test: refresh token falla con token inválido
     * Requirements: 3.5, 3.6
     */
    @Test
    void testRefreshToken_Fails_WithInvalidToken() {
        // Arrange
        String invalidToken = "invalid-refresh-token";
        when(jwtTokenProvider.validateToken(invalidToken)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(invalidToken))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessageContaining("Invalid or expired refresh token");

        // Verify token was validated
        verify(jwtTokenProvider).validateToken(invalidToken);
        
        // Verify no further processing occurred
        verify(jwtTokenProvider, never()).getUserIdFromToken(anyString());
        verify(userRepository, never()).findById(anyLong());
        verify(jwtTokenProvider, never()).generateAccessToken(any());
    }

    /**
     * Test: refresh token falla con token expirado
     * Requirements: 3.5, 3.6
     */
    @Test
    void testRefreshToken_Fails_WithExpiredToken() {
        // Arrange
        String expiredToken = "expired-refresh-token";
        when(jwtTokenProvider.validateToken(expiredToken)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(expiredToken))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessageContaining("Invalid or expired refresh token");

        // Verify validation failed
        verify(jwtTokenProvider).validateToken(expiredToken);
    }
}
