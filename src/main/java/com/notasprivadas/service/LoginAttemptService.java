package com.notasprivadas.service;

import com.notasprivadas.model.LoginAttempt;
import com.notasprivadas.repository.LoginAttemptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**Servicio para gestionar intentos fallidos de login y protección contra ataques de fuerza bruta. */
@Service
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;
    
    /**Número máximo de intentos fallidos antes de bloquear la cuenta.*/
    @Value("${security.lockout.max-attempts:5}")
    private int maxAttempts;
    
    /**Duración del bloqueo en minutos.*/
    @Value("${security.lockout.duration-minutes:15}")
    private int lockoutDurationMinutes;

    
    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository) {
        this.loginAttemptRepository = loginAttemptRepository;
    }

    /**Registra un intento fallido de login para el email especificado.*/
    @Transactional
    public void recordFailedAttempt(String email) {
        LoginAttempt attempt = loginAttemptRepository.findByEmail(email)
                .orElse(new LoginAttempt(email));
        
        // Incrementar contador de intentos
        attempt.setAttemptCount(attempt.getAttemptCount() + 1);
        attempt.setLastAttemptTime(LocalDateTime.now());
        
        // Si se alcanza el máximo de intentos, bloquear la cuenta
        if (attempt.getAttemptCount() >= maxAttempts) {
            attempt.setLockedUntil(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
        }
        
        loginAttemptRepository.save(attempt);
    }

    /**Verifica si una cuenta está actualmente bloqueada. */
    @Transactional
    public boolean isBlocked(String email) {
        return loginAttemptRepository.findByEmail(email)
                .map(attempt -> {
                    // Si el bloqueo ha expirado, limpiar el registro
                    if (!attempt.isLocked()) {
                        loginAttemptRepository.delete(attempt);
                        return false;
                    }
                    return true;
                })
                .orElse(false);
    }

    /**Calcula el tiempo restante de bloqueo en segundos para un email.*/
    @Transactional(readOnly = true)
    public long getRemainingLockoutTime(String email) {
        return loginAttemptRepository.findByEmail(email)
                .map(LoginAttempt::getRemainingLockoutSeconds)
                .orElse(0L);
    }

    /**Resetea el contador de intentos fallidos para un email.*/
    @Transactional
    public void resetAttempts(String email) {
        loginAttemptRepository.findByEmail(email)
                .ifPresent(loginAttemptRepository::delete);
    }
}
