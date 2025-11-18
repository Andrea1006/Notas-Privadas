package com.notasprivadas.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para solicitudes de renovación de token JWT.
 */
public class RefreshTokenRequest {

    /**Refresh token JWT que se usará para generar un nuevo access token.*/
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;



    public RefreshTokenRequest() {
    }

    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }



    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
