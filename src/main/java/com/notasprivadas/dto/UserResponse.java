package com.notasprivadas.dto;

import java.time.LocalDateTime;
import java.util.Set;

/**DTO para respuestas que contienen información de usuario.*/
public class UserResponse {

    /**ID único del usuario.*/
    private Long id;

    /**Email del usuario.*/
    private String email;

    /**Roles asignados al usuario (ej: ROLE_USER, ROLE_ADMIN). */
    private Set<String> roles;

    /**Fecha y hora de creación del usuario.*/
    private LocalDateTime createdAt;



    public UserResponse() {
    }

    public UserResponse(Long id, String email, Set<String> roles, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.roles = roles;
        this.createdAt = createdAt;
    }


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

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
