package com.notasprivadas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**DTO para solicitudes de registro de usuario.
 */
public class RegisterRequest {

    /** Email del usuario. Debe tener formato válido.*/
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /**Contraseña del usuario.
     * Debe tener al menos 10 caracteres, 1 mayúscula, 1 minúscula y 1 dígito. */
    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{10,}$",
        message = "Password must be at least 10 characters with 1 uppercase, 1 lowercase, and 1 digit"
    )
    private String password;

    /**Indica si el usuario debe tener rol de administrador.*/
    @NotNull(message = "Admin flag is required")
    private Boolean admin;


    public RegisterRequest() {
    }

    public RegisterRequest(String email, String password, Boolean admin) {
        this.email = email;
        this.password = password;
        this.admin = admin;
    }



    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }
}
