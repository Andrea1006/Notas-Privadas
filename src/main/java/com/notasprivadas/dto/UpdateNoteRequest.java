package com.notasprivadas.dto;

import jakarta.validation.constraints.Size;

/**DTO para solicitudes de actualización de notas. */
public class UpdateNoteRequest {

    /**Título de la nota (opcional). */
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    /**Contenido de la nota (opcional)..*/
    @Size(max = 10000, message = "Content must not exceed 10000 characters")
    private String content;


    public UpdateNoteRequest() {
    }

    public UpdateNoteRequest(String title, String content) {
        this.title = title;
        this.content = content;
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
}
