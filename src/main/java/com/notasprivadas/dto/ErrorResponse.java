package com.notasprivadas.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/**Clase de respuesta estándar para errores de la API.*/
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**Timestamp cuando ocurrió el error.*/
    private LocalDateTime timestamp;

    /**Código de estado HTTP.*/
    private int status;

    /**Nombre del error HTTP (ej: "Bad Request", "Not Found").*/
    private String error;

    /**Mensaje descriptivo del error. */
    private String message;

    /**Ruta del request que causó el error.*/
    private String path;

    /**Lista de errores de validación detallados (opcional).*/
    private List<ValidationError> errors;

    private Object additionalInfo;


    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    
    public ErrorResponse(int status, String error, String message, String path) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }



    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public void setErrors(List<ValidationError> errors) {
        this.errors = errors;
    }

    public Object getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(Object additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    /**
     * Clase interna para representar errores de validación individuales.
     */
    public static class ValidationError {
        /**
         * Nombre del campo que falló la validación.
         */
        private String field;

        /**
         * Mensaje de error de validación.
         */
        private String message;

        /**
         * Valor rechazado (opcional).
         */
        private Object rejectedValue;

        /**
         * Constructor por defecto.
         */
        public ValidationError() {
        }

        /**
         * Constructor con parámetros.
         * 
         * @param field Nombre del campo
         * @param message Mensaje de error
         * @param rejectedValue Valor rechazado
         */
        public ValidationError(String field, String message, Object rejectedValue) {
            this.field = field;
            this.message = message;
            this.rejectedValue = rejectedValue;
        }

        // Getters y Setters

        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getRejectedValue() {
            return rejectedValue;
        }

        public void setRejectedValue(Object rejectedValue) {
            this.rejectedValue = rejectedValue;
        }
    }
}
