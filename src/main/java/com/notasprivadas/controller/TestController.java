package com.notasprivadas.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador temporal para verificar configuración.
 * ELIMINAR EN PRODUCCIÓN.
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("accessTokenExpirationMs", accessTokenExpiration);
        config.put("accessTokenExpirationMinutes", accessTokenExpiration / 60000.0);
        config.put("refreshTokenExpirationMs", refreshTokenExpiration);
        config.put("refreshTokenExpirationMinutes", refreshTokenExpiration / 60000.0);
        return config;
    }
}
