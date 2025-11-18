package com.notasprivadas.exception;

/**
 * Excepción lanzada cuando se intenta acceder a una cuenta bloqueada temporalmente.
 * 
 * Esta excepción se lanza cuando:
 * - Un usuario ha excedido el número máximo de intentos fallidos de login
 * - La cuenta está en período de lockout temporal (por defecto 15 minutos)
 */
public class AccountLockedException extends RuntimeException {

    /**Tiempo restante de bloqueo en segundos.*/
    private final long remainingSeconds;


    public AccountLockedException(String message, long remainingSeconds) {
        super(message);
        this.remainingSeconds = remainingSeconds;
    }

    
    public long getRemainingSeconds() {
        return remainingSeconds;
    }
}
