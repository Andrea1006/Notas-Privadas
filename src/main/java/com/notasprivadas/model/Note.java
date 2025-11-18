package com.notasprivadas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Entidad Note que representa una nota privada de un usuario.
 * Cada nota está asociada a un único usuario mediante userId.
 * El sistema verifica ownership antes de permitir operaciones de lectura/escritura.
 * 
 * @see com.notasprivadas.repository.NoteRepository
 * @see com.notasprivadas.service.NotesService
 */
@Entity
@Table(name = "notes")
public class Note {

    /**
     * Identificador único de la nota.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Título de la nota.
     * Máximo 200 caracteres.
     */
    @Column(nullable = false, length = 200)
    @NotBlank(message = "Título no puede estar vacío")
    @Size(max = 200, message = "Título no puede exceder 200 caracteres")
    private String title;

    /**
     * Contenido de la nota.
     * Se almacena como TEXT para soportar contenido extenso (hasta 10,000 caracteres).
     */
    @Column(columnDefinition = "TEXT")
    @Size(max = 10000, message = "Contenido no puede exceder 10,000 caracteres")
    private String content;

    /**
     * ID del usuario propietario de la nota.
     * Se utiliza para verificar ownership en todas las operaciones.
     * No se usa @ManyToOne para evitar lazy loading y mantener simplicidad.
     */
    @Column(nullable = false)
    @NotNull(message = "UserId no puede ser nulo")
    private Long userId;

    /**
     * Fecha y hora de creación de la nota.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha y hora de última actualización de la nota.
     */
    @Column
    private LocalDateTime updatedAt;

    /**
     * Constructor por defecto requerido por JPA.
     */
    public Note() {
    }

    /**
     * Constructor con campos principales.
     * 
     * @param title Título de la nota
     * @param content Contenido de la nota
     * @param userId ID del usuario propietario
     */
    public Note(String title, String content, Long userId) {
        this.title = title;
        this.content = content;
        this.userId = userId;
    }

    /**
     * Callback ejecutado antes de persistir la entidad.
     * Establece la fecha de creación.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Callback ejecutado antes de actualizar la entidad.
     * Actualiza la fecha de modificación.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", userId=" + userId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
