package com.notasprivadas.exception;

/**
 * Excepción lanzada cuando un usuario intenta acceder a un recurso que no le pertenece
 * o para el cual no tiene permisos suficientes.*/
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}
