package com.notasprivadas.dto;

/**
 * DTO para respuestas de autenticación JWT. 
 */
public class JwtResponse {

    /**Token de acceso JWT*/
    private String accessToken;

    /**Token de refresh JWT*/
    private String refreshToken;

    /**Tipo de token (siempre "Bearer" para JWT).*/
    private String tokenType = "Bearer";

    /**Tiempo de expiración del access token en segundos.*/
    private Long expiresIn;


    public JwtResponse() {
    }

    public JwtResponse(String accessToken, String refreshToken, Long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }


    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
