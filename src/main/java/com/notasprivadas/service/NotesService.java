package com.notasprivadas.service;

import com.notasprivadas.dto.CreateNoteRequest;
import com.notasprivadas.dto.NoteResponse;
import com.notasprivadas.dto.UpdateNoteRequest;
import com.notasprivadas.exception.AccessDeniedException;
import com.notasprivadas.exception.ResourceNotFoundException;
import com.notasprivadas.model.Note;
import com.notasprivadas.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**Servicio para gestión de notas.*/
@Service
@Transactional
public class NotesService {

    private final NoteRepository noteRepository;

    public NotesService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    /**Crea una nueva nota asociada al usuario autenticado.*/
    public NoteResponse createNote(CreateNoteRequest request, Long userId) {
        // Crear entidad Note asociada al usuario autenticado
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setUserId(userId);

        // Persistir en base de datos
        Note savedNote = noteRepository.save(note);

        // Convertir a DTO y retornar
        return convertToResponse(savedNote);
    }

    /** Obtiene todas las notas del usuario autenticado.*/
    @Transactional(readOnly = true)
    public List<NoteResponse> getUserNotes(Long userId) {
        // Buscar todas las notas del usuario
        List<Note> notes = noteRepository.findByUserId(userId);

        // Convertir a DTOs y retornar
        return notes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**Obtiene una nota específica verificando ownership.*/
    @Transactional(readOnly = true)
    public NoteResponse getNoteById(Long noteId, Long userId) {
        // Verificar si la nota existe en absoluto
        boolean noteExists = noteRepository.existsById(noteId);

        if (!noteExists) {
            // Nota no existe -> 404
            throw new ResourceNotFoundException("Note not found with id: " + noteId);
        }

        // Buscar nota verificando ownership
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> 
                    //Nota existe pero no pertenece al usuario -> 403
                    new AccessDeniedException("You do not have permission to access this note")
                );

        return convertToResponse(note);
    }

    /**Actualiza una nota existente verificando ownership.*/
    public NoteResponse updateNote(Long noteId, UpdateNoteRequest request, Long userId) {
        // Verificar ownership y obtener nota
        // Reutilizamos la lógica de getNoteById que ya verifica ownership
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> {
                    // Verificar si existe para dar mensaje apropiado
                    boolean exists = noteRepository.existsById(noteId);
                    if (!exists) {
                        return new ResourceNotFoundException("Note not found with id: " + noteId);
                    } else {
                        return new AccessDeniedException("You do not have permission to update this note");
                    }
                });

        // Actualizar solo los campos proporcionados
        if (request.getTitle() != null) {
            note.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            note.setContent(request.getContent());
        }

        // Persistir cambios
        Note updatedNote = noteRepository.save(note);

        return convertToResponse(updatedNote);
    }

    /**Elimina una nota verificando ownership. */
    public void deleteNote(Long noteId, Long userId) {
        // Verificar ownership antes de eliminar
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> {
                    // Verificar si existe para dar mensaje apropiado
                    boolean exists = noteRepository.existsById(noteId);
                    if (!exists) {
                        return new ResourceNotFoundException("Note not found with id: " + noteId);
                    } else {
                        return new AccessDeniedException("You do not have permission to delete this note");
                    }
                });

        // Eliminar nota
        noteRepository.delete(note);
    }

    /**Elimina una nota como ADMIN sin verificar ownership.*/
    public void deleteNoteAsAdmin(Long noteId) {
        // Buscar nota sin verificar ownership
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> 
                    new ResourceNotFoundException("Note not found with id: " + noteId)
                );

        // Eliminar nota
        noteRepository.delete(note);
    }


    /**Convierte una entidad Note a NoteResponse DTO.*/
    private NoteResponse convertToResponse(Note note) {
        NoteResponse response = new NoteResponse();
        response.setId(note.getId());
        response.setTitle(note.getTitle());
        response.setContent(note.getContent());
        response.setUserId(note.getUserId());
        response.setCreatedAt(note.getCreatedAt());
        response.setUpdatedAt(note.getUpdatedAt());
        return response;
    }
}
