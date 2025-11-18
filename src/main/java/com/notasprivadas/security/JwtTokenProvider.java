package com.notasprivadas.security;

import com.notasprivadas.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**Proveedor de tokens JWT para autenticación*/
@Component
public class JwtTokenProvider {

    /**Secret key para firmar los tokens JWT.*/
    @Value("${jwt.secret}")
    private String jwtSecret;

    /**Tiempo de expiración del access token en milisegundos.*/
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;


    /**Tiempo de expiración del refresh token */
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;


    /**Genera un access token JWT para el usuario especificado.*/
    public String generateAccessToken(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User must not be null and must have an ID");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("email", user.getEmail())
                .claim("roles", user.getRoles())
                .claim("type", "access")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**Genera un refresh token JWT para el usuario especificado.*/
    public String generateRefreshToken(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User must not be null and must have an ID");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpiration);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**Valida un token JWT verificando su firma y expiración.*/
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SignatureException ex) {
            // Firma inválida
            return false;
        } catch (io.jsonwebtoken.security.WeakKeyException ex) {
            // Clave débil o incompatible
            return false;
        } catch (SecurityException ex) {
            // Firma inválida (fallback)
            return false;
        } catch (MalformedJwtException ex) {
            // Token malformado
            return false;
        } catch (ExpiredJwtException ex) {
            // Token expirado
            return false;
        } catch (UnsupportedJwtException ex) {
            // Token no soportado
            return false;
        } catch (IllegalArgumentException ex) {
            // Claims vacíos
            return false;
        }
    }

    /**Extrae el userId del token JWT.*/
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaims(token);
        Object userIdObj = claims.get("userId");

        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else {
            throw new JwtException("Invalid userId claim in token");
        }
    }

    /**Extrae el email del token*/
    public String getEmailFromToken(String token) {
        Claims claims = getClaims(token);
        return claims.get("email", String.class);
    }

    /**Extrae los roles del token JWT.*/
    public List<String> getRolesFromToken(String token) {
        Claims claims = getClaims(token);
        Object rolesObj = claims.get("roles");

        if (rolesObj instanceof List) {
            return ((List<?>) rolesObj).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    /**Extrae todos los claims del token JWT.*/
    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**Obtiene la clave de firma para los tokens JWT. */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
