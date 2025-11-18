package com.notasprivadas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Entidad LoginAttempt que rastrea intentos fallidos de login por usuario.
 * Implementa protección contra ataques de fuerza bruta mediante lockout temporal.
 */
@Entity
@Table(name = "login_attempts", indexes = {
    @Index(name = "idx_email", columnList = "email", unique = true)
})
public class LoginAttempt {

    /**
     * Identificador único del registro de intento.*/
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    /**
     * Email del usuario que intenta autenticarse.*/
    @Column(unique = true, nullable = false)
    @Email(message = "Email debe tener formato válido")
    @NotBlank(message = "Email no puede estar vacío")
    private String email;


    /**
     * Contador de intentos fallidos consecutivos.*/
    @Column(nullable = false)
    @NotNull(message = "Attempt count no puede ser nulo")
    private Integer attemptCount = 0;


    /**
     * Timestamp del último intento fallido.
     * Se utiliza para calcular si el bloqueo ha expirado.*/
    @Column
    private LocalDateTime lastAttemptTime;

    /**
     * Timestamp hasta el cual la cuenta está bloqueada.
     * Si es null o está en el pasado, la cuenta no está bloqueada.
     * Se establece a (lastAttemptTime + 15 minutos) tras 5 intentos fallidos.
     */
    @Column
    private LocalDateTime lockedUntil;


    public LoginAttempt() {
    }

    public LoginAttempt(String email) {
        this.email = email;
        this.attemptCount = 0;
    }


    /**Constructor completo.*/
    public LoginAttempt(String email, Integer attemptCount, LocalDateTime lastAttemptTime, LocalDateTime lockedUntil) {
        this.email = email;
        this.attemptCount = attemptCount;
        this.lastAttemptTime = lastAttemptTime;
        this.lockedUntil = lockedUntil;
    }


    /**Verifica si la cuenta está actualmente bloqueada.*/
    public boolean isLocked() {
        return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
    }

    /** Calcula el tiempo restante de bloqueo en segundos.*/
    public long getRemainingLockoutSeconds() {
        if (!isLocked()) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), lockedUntil).getSeconds();
    }
    

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public LocalDateTime getLastAttemptTime() {
        return lastAttemptTime;
    }

    public void setLastAttemptTime(LocalDateTime lastAttemptTime) {
        this.lastAttemptTime = lastAttemptTime;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    @Override
    public String toString() {
        return "LoginAttempt{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", attemptCount=" + attemptCount +
                ", lastAttemptTime=" + lastAttemptTime +
                ", lockedUntil=" + lockedUntil +
                ", isLocked=" + isLocked() +
                '}';
    }
}
