package com.notasprivadas.security;

import com.notasprivadas.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for JwtTokenProvider.
 * 
 * Tests cover:
 * - Access token generation
 * - Refresh token generation
 * - Token validation (including expired tokens)
 * - Claims extraction (userId, email, roles)
 */
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    
    private static final String TEST_SECRET = "test-secret-key-for-jwt-token-provider-must-be-long-enough";
    private static final long ACCESS_TOKEN_EXPIRATION = 3600000L; // 1 hour
    private static final long REFRESH_TOKEN_EXPIRATION = 604800000L; // 7 days
    
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        
        // Set private fields using ReflectionTestUtils
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "accessTokenExpiration", ACCESS_TOKEN_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshTokenExpiration", REFRESH_TOKEN_EXPIRATION);
        
        // Create test user
        testUser = new User("test@example.com", "hashedPassword123");
        testUser.setId(1L);
        testUser.setRoles(Set.of("ROLE_USER", "ROLE_ADMIN"));
    }

    /**
     * Test: generación de access token válido
     * Verifies that a valid access token is generated with correct claims
     */
    @Test
    void generateAccessToken_ShouldReturnValidToken() {
        // When
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        // Verify token is valid
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        
        // Verify claims
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(1L);
        assertThat(jwtTokenProvider.getEmailFromToken(token)).isEqualTo("test@example.com");
        
        List<String> roles = jwtTokenProvider.getRolesFromToken(token);
        assertThat(roles).containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    /**
     * Test: generación de access token con tipo correcto
     * Verifies that access token contains the correct type claim
     */
    @Test
    void generateAccessToken_ShouldContainAccessType() {
        // When
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // Then - Parse token manually to verify type claim
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        var claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        assertThat(claims.get("type")).isEqualTo("access");
    }

    /**
     * Test: generación de access token falla con usuario null
     */
    @Test
    void generateAccessToken_WithNullUser_ShouldThrowException() {
        // When/Then
        assertThatThrownBy(() -> jwtTokenProvider.generateAccessToken(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User must not be null");
    }

    /**
     * Test: generación de access token falla con usuario sin ID
     */
    @Test
    void generateAccessToken_WithUserWithoutId_ShouldThrowException() {
        // Given
        User userWithoutId = new User("test@example.com", "password");
        // ID is null
        
        // When/Then
        assertThatThrownBy(() -> jwtTokenProvider.generateAccessToken(userWithoutId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must have an ID");
    }

    /**
     * Test: generación de refresh token válido
     * Verifies that a valid refresh token is generated
     */
    @Test
    void generateRefreshToken_ShouldReturnValidToken() {
        // When
        String token = jwtTokenProvider.generateRefreshToken(testUser);
        
        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        
        // Verify token is valid
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        
        // Verify userId claim
        assertThat(jwtTokenProvider.getUserIdFromToken(token)).isEqualTo(1L);
    }

    /**
     * Test: generación de refresh token con tipo correcto
     * Verifies that refresh token contains the correct type claim
     */
    @Test
    void generateRefreshToken_ShouldContainRefreshType() {
        // When
        String token = jwtTokenProvider.generateRefreshToken(testUser);
        
        // Then - Parse token manually to verify type claim
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        var claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        assertThat(claims.get("type")).isEqualTo("refresh");
    }

    /**
     * Test: generación de refresh token falla con usuario null
     */
    @Test
    void generateRefreshToken_WithNullUser_ShouldThrowException() {
        // When/Then
        assertThatThrownBy(() -> jwtTokenProvider.generateRefreshToken(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User must not be null");
    }

    /**
     * Test: validación de token expirado retorna false
     * Verifies that expired tokens are correctly identified as invalid
     */
    @Test
    void validateToken_WithExpiredToken_ShouldReturnFalse() {
        // Given - Create an expired token manually
        Date now = new Date();
        Date expiredDate = new Date(now.getTime() - 1000); // 1 second ago
        
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        String expiredToken = Jwts.builder()
                .subject(testUser.getEmail())
                .claim("userId", testUser.getId())
                .claim("email", testUser.getEmail())
                .issuedAt(new Date(now.getTime() - 2000))
                .expiration(expiredDate)
                .signWith(key)
                .compact();
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(expiredToken);
        
        // Then
        assertThat(isValid).isFalse();
    }

    /**
     * Test: validación de token con firma inválida retorna false
     */
    @Test
    void validateToken_WithInvalidSignature_ShouldReturnFalse() {
        // Given - Create token with different secret
        String differentSecret = "different-secret-key-that-is-long-enough-for-hmac-sha256-algorithm";
        SecretKey differentKey = Keys.hmacShaKeyFor(differentSecret.getBytes(StandardCharsets.UTF_8));
        
        String tokenWithDifferentSignature = Jwts.builder()
                .subject(testUser.getEmail())
                .claim("userId", testUser.getId())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(differentKey)
                .compact();
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(tokenWithDifferentSignature);
        
        // Then
        assertThat(isValid).isFalse();
    }

    /**
     * Test: validación de token malformado retorna false
     */
    @Test
    void validateToken_WithMalformedToken_ShouldReturnFalse() {
        // Given
        String malformedToken = "this.is.not.a.valid.jwt.token";
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(malformedToken);
        
        // Then
        assertThat(isValid).isFalse();
    }

    /**
     * Test: validación de token válido retorna true
     */
    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        // Given
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(token);
        
        // Then
        assertThat(isValid).isTrue();
    }

    /**
     * Test: extracción correcta de userId del token
     * Verifies that userId is correctly extracted from token claims
     */
    @Test
    void getUserIdFromToken_ShouldReturnCorrectUserId() {
        // Given
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // When
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        
        // Then
        assertThat(userId).isEqualTo(1L);
    }

    /**
     * Test: extracción correcta de email del token
     * Verifies that email is correctly extracted from token claims
     */
    @Test
    void getEmailFromToken_ShouldReturnCorrectEmail() {
        // Given
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // When
        String email = jwtTokenProvider.getEmailFromToken(token);
        
        // Then
        assertThat(email).isEqualTo("test@example.com");
    }

    /**
     * Test: extracción correcta de roles del token
     * Verifies that roles are correctly extracted from token claims
     */
    @Test
    void getRolesFromToken_ShouldReturnCorrectRoles() {
        // Given
        String token = jwtTokenProvider.generateAccessToken(testUser);
        
        // When
        List<String> roles = jwtTokenProvider.getRolesFromToken(token);
        
        // Then
        assertThat(roles).isNotNull();
        assertThat(roles).hasSize(2);
        assertThat(roles).containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    /**
     * Test: extracción de roles de token sin roles retorna lista vacía
     */
    @Test
    void getRolesFromToken_WithNoRoles_ShouldReturnEmptyList() {
        // Given - Create user without roles
        User userWithoutRoles = new User("noroles@example.com", "password");
        userWithoutRoles.setId(2L);
        userWithoutRoles.setRoles(Set.of());
        
        String token = jwtTokenProvider.generateAccessToken(userWithoutRoles);
        
        // When
        List<String> roles = jwtTokenProvider.getRolesFromToken(token);
        
        // Then
        assertThat(roles).isNotNull();
        assertThat(roles).isEmpty();
    }

    /**
     * Test: tokens de access y refresh tienen diferentes tiempos de expiración
     */
    @Test
    void accessAndRefreshTokens_ShouldHaveDifferentExpirations() {
        // Given
        String accessToken = jwtTokenProvider.generateAccessToken(testUser);
        String refreshToken = jwtTokenProvider.generateRefreshToken(testUser);
        
        // When - Parse tokens to get expiration
        SecretKey key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
        
        var accessClaims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(accessToken)
                .getPayload();
        
        var refreshClaims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(refreshToken)
                .getPayload();
        
        Date accessExpiration = accessClaims.getExpiration();
        Date refreshExpiration = refreshClaims.getExpiration();
        
        // Then - Refresh token should expire much later than access token
        assertThat(refreshExpiration).isAfter(accessExpiration);
        
        // Verify approximate expiration times (with some tolerance for test execution time)
        long accessExpirationTime = accessExpiration.getTime() - accessClaims.getIssuedAt().getTime();
        long refreshExpirationTime = refreshExpiration.getTime() - refreshClaims.getIssuedAt().getTime();
        
        assertThat(accessExpirationTime).isBetween(ACCESS_TOKEN_EXPIRATION - 1000, ACCESS_TOKEN_EXPIRATION + 1000);
        assertThat(refreshExpirationTime).isBetween(REFRESH_TOKEN_EXPIRATION - 1000, REFRESH_TOKEN_EXPIRATION + 1000);
    }
}
