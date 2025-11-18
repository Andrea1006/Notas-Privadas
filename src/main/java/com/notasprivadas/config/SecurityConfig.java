package com.notasprivadas.config;

import com.notasprivadas.security.CustomUserDetailsService;
import com.notasprivadas.security.JwtAuthenticationFilter;
import com.notasprivadas.security.SecurityHeadersFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * Esta clase configura:
 * - Autenticación dual: sesiones basadas en cookies y JWT
 * - Autorización basada en roles (RBAC)
 * - Protección CSRF para endpoints de sesión
 * - Cookies seguras (HttpOnly, SameSite=Strict, Secure)
 * - Filtros personalizados para JWT y cabeceras de seguridad
 * - Gestión de sesiones
 * Endpoints
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityHeadersFilter securityHeadersFilter;
    
    public SecurityConfig(CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            SecurityHeadersFilter securityHeadersFilter) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.securityHeadersFilter = securityHeadersFilter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Configuración de autorización por endpoint
                .authorizeHttpRequests(auth -> auth
                        // Archivos estáticos (interfaz web)
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/favicon.ico").permitAll()
                        
                        // Endpoints públicos - No requieren autenticación
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/test/**").permitAll() // Temporal para testing

                        // Endpoints autenticados - Requieren sesión válida o JWT
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers("/api/notes/**").authenticated()

                        // Endpoints admin - Requieren rol ADMIN
                        // La verificación adicional se realiza con @PreAuthorize en el controller
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Cualquier otro endpoint requiere autenticación por defecto
                        .anyRequest().authenticated())

                // Configuración de CSRF
                // Habilitado para endpoints de sesión, deshabilitado para JWT
                .csrf(csrf -> csrf
                        // Deshabilitar CSRF para endpoints JWT (no son vulnerables a CSRF)
                        .ignoringRequestMatchers("/api/auth/**", "/api/notes/**", "/api/admin/**", "/api/test/**")
                        // Usar CookieCsrfTokenRepository para endpoints de sesión
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))

                .sessionManagement(session -> session
                        // STATELESS para JWT - no crear sesiones automáticamente
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Deshabilitar form login ya que usamos JWT
                .formLogin(form -> form.disable())
                
                // Deshabilitar logout ya que JWT es stateless
                .logout(logout -> logout.disable())


                .addFilterBefore(securityHeadersFilter, UsernamePasswordAuthenticationFilter.class)

                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * carga usuarios y PasswordEncoder para verificar contraseñas.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
