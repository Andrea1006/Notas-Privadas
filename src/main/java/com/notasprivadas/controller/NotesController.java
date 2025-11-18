package com.notasprivadas.controller;

import com.notasprivadas.dto.CreateNoteRequest;
import com.notasprivadas.dto.NoteResponse;
import com.notasprivadas.dto.UpdateNoteRequest;
import com.notasprivadas.service.NotesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**Controlador REST para operaciones de notas*/
@RestController
@RequestMapping("/api/notes")
public class NotesController {

    private final NotesService notesService;

    public NotesController(NotesService notesService) {
        this.notesService = notesService;
    }

    /** Crea una nueva nota asociada al usuario autenticado. */
    @PostMapping
    public ResponseEntity<NoteResponse> createNote(
            @Valid @RequestBody CreateNoteRequest request,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuthentication(authentication);
        NoteResponse response = notesService.createNote(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }



    /**Lista todas las notas del usuario autenticado.*/
    @GetMapping
    public ResponseEntity<List<NoteResponse>> getUserNotes(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        List<NoteResponse> notes = notesService.getUserNotes(userId);
        return ResponseEntity.ok(notes);
    }



    /**Obtiene una nota específica por ID. */
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(
            @PathVariable Long id,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuthentication(authentication);
        NoteResponse response = notesService.getNoteById(id, userId);
        return ResponseEntity.ok(response);
    }



    /**Actualiza una nota existente.*/
    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNote(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNoteRequest request,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuthentication(authentication);
        NoteResponse response = notesService.updateNote(id, request, userId);
        return ResponseEntity.ok(response);
    }



    /**Elimina una nota existente.(Solo Admin)*/
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long id,
            Authentication authentication) {
        
        // Los ADMIN pueden eliminar cualquier nota sin verificar ownership
        notesService.deleteNoteAsAdmin(id);
        return ResponseEntity.noContent().build();
    }

    
    /*Extrae el userId del objeto Authentication.*/
    private Long getUserIdFromAuthentication(Authentication authentication) {
        // El principal contiene el userId como String (establecido por JwtAuthenticationFilter)
        return Long.parseLong(authentication.getName());
    }
}
