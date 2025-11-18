package com.notasprivadas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para solicitudes de creación de notas.
 * Contiene validaciones para título y contenido. */
public class CreateNoteRequest {

    /**Título de la nota. No puede estar vacío y tiene un límite de 200 caracteres.*/
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    /**Contenido de la nota. Tiene un límite de 10000 caracteres.*/
    @Size(max = 10000, message = "Content must not exceed 10000 characters")
    private String content;



    public CreateNoteRequest() {
    }

    public CreateNoteRequest(String title, String content) {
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
