package com.notasprivadas.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Filtro que añade cabeceras de seguridad HTTP a todas las responses. */
@Component
public class SecurityHeadersFilter extends OncePerRequestFilter {

    /**Filtra cada request HTTP para añadir cabeceras de seguridad a la response.*/
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        

        // Temporalmente relajado para desarrollo de interfaz
        response.setHeader("Content-Security-Policy", "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'");

        if (request.isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        // Evita que archivos maliciosos sean interpretados como scripts
        response.setHeader("X-Content-Type-Options", "nosniff");

        // Protege privacidad al no exponer URLs internas con información sensible
        response.setHeader("Referrer-Policy", "no-referrer");

        // La página no puede ser cargada en iframes
        response.setHeader("X-Frame-Options", "DENY");

        // Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
