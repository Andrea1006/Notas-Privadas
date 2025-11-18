package com.notasprivadas.service;

import com.notasprivadas.dto.JwtResponse;
import com.notasprivadas.dto.LoginRequest;
import com.notasprivadas.dto.RegisterRequest;
import com.notasprivadas.dto.UserResponse;
import com.notasprivadas.exception.AccountLockedException;
import com.notasprivadas.exception.DuplicateResourceException;
import com.notasprivadas.exception.ResourceNotFoundException;
import com.notasprivadas.model.User;
import com.notasprivadas.repository.UserRepository;
import com.notasprivadas.security.JwtTokenProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**Servicio de autenticación que gestiona registro, login y operaciones relacionadas con usuarios.*/
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginAttemptService loginAttemptService;
    
    /**
     * Tiempo de expiración del access token en milisegundos.
     * Inyectado desde configuración jwt.access-token-expiration.
     */
    @org.springframework.beans.factory.annotation.Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.loginAttemptService = loginAttemptService;
    }

    /**Registra un nuevo usuario en el sistema.*/
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Requirement 1.4: Validar que el email no exista
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        // Hashear contraseña con BCrypt
        String hashedPassword = passwordEncoder.encode(request.getPassword());


        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(hashedPassword);
        
        // Asignar roles según el parámetro admin
        Set<String> roles = new HashSet<>();
        if (Boolean.TRUE.equals(request.getAdmin())) {
            roles.add("ROLE_ADMIN");
            roles.add("ROLE_USER"); // Admin también tiene permisos de usuario
        } else {
            roles.add("ROLE_USER");
        }
        user.setRoles(roles);

        // Guardar usuario en base de datos
        User savedUser = userRepository.save(user);

        //Retornar UserResponse sin contraseña
        return convertToUserResponse(savedUser);
    }

    /**Autentica un usuario y genera tokens JWT.*/
    @Transactional
    public JwtResponse loginWithJwt(LoginRequest request) {
        String email = request.getEmail();

        // Verificar si la cuenta está bloqueada
        if (loginAttemptService.isBlocked(email)) {
            long remainingSeconds = loginAttemptService.getRemainingLockoutTime(email);
            throw new AccountLockedException(
                "Account is temporarily locked due to multiple failed login attempts. Try again in " + 
                remainingSeconds + " seconds.",
                remainingSeconds
            );
        }

        //Buscar usuario por email
        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Validar contraseña con BCrypt
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // Registrar intento fallido
            loginAttemptService.recordFailedAttempt(email);
            throw new BadCredentialsException("Invalid email or password");
        }

        //Login exitoso, resetear intentos fallidos
        loginAttemptService.resetAttempts(email);

        //Generar tokens JWT con userId, email y roles
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        // Retornar JwtResponse con tokens y tiempo de expiración
        // Convertir milisegundos a segundos para expiresIn
        Long expiresInSeconds = accessTokenExpiration / 1000;
        return new JwtResponse(accessToken, refreshToken, expiresInSeconds);
    }

    /**Renueva un access token usando un refresh token válido.*/
    @Transactional(readOnly = true)
    public JwtResponse refreshToken(String refreshToken) {
        // Validar refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        // Extraer userId del refresh token
        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);

        // Buscar usuario en base de datos
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        //  Generar nuevo access token
        String newAccessToken = jwtTokenProvider.generateAccessToken(user);

        // Retornar nuevo access token con el mismo refresh token
        // Convertir milisegundos a segundos para expiresIn
        Long expiresInSeconds = accessTokenExpiration / 1000;
        return new JwtResponse(newAccessToken, refreshToken, expiresInSeconds);
    }


    /**Obtiene la información del usuario actualmente autenticado.*/
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        // Obtener autenticación del SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getPrincipal())) {
            // Retornar 401 si no hay autenticación
            throw new BadCredentialsException("No authenticated user found");
        }

        // Extraer email del principal
        String email = authentication.getName();

        // Buscar usuario en base de datos
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        //Retornar UserResponse sin contraseña, con roles
        return convertToUserResponse(user);
    }

    /**Convierte una entidad User a UserResponse DTO.*/
    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setRoles(user.getRoles());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
