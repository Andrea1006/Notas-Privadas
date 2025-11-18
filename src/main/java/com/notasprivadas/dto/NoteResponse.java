package com.notasprivadas.dto;

import java.time.LocalDateTime;

/**DTO para respuestas que contienen información de notas. */
public class NoteResponse {

    /**ID único de la nota.*/
    private Long id;

    /**Título de la nota.*/
    private String title;

    /**Contenido de la nota*/
    private String content;

    /**ID del usuario propietario de la nota.*/
    private Long userId;

    /**Fecha y hora de creación de la nota.*/
    private LocalDateTime createdAt;

    /**Fecha y hora de última actualización de la nota.*/
    private LocalDateTime updatedAt;



    public NoteResponse() {
    }

    public NoteResponse(Long id, String title, String content, Long userId, 
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.userId = userId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }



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
}
