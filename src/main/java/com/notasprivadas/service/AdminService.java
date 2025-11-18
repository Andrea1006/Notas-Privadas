package com.notasprivadas.service;

import com.notasprivadas.dto.NoteResponse;
import com.notasprivadas.dto.UserResponse;
import com.notasprivadas.exception.ResourceNotFoundException;
import com.notasprivadas.model.User;
import com.notasprivadas.repository.NoteRepository;
import com.notasprivadas.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**Servicio de administración que proporciona funcionalidades para gestionar usuarios.*/
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;

    public AdminService(UserRepository userRepository, NoteRepository noteRepository) {
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
    }

    /**
     * Lista todos los usuarios del sistema sin incluir contraseñas.
     * Incluye información de roles asignados y estado de bloqueo.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        // Obtener todos los usuarios de la base de datos
        List<User> users = userRepository.findAll();
        
        return users.stream()
                .map(this::convertToUserResponse)
                .collect(Collectors.toList());
    }

    /**Obtiene todas las notas de un usuario específico.*/
    @Transactional(readOnly = true)
    public List<NoteResponse> getUserNotes(Long userId) {
        // Verificar que el usuario existe
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        return noteRepository.findByUserId(userId).stream()
                .map(note -> new NoteResponse(
                        note.getId(),
                        note.getTitle(),
                        note.getContent(),
                        note.getUserId(),
                        note.getCreatedAt(),
                        note.getUpdatedAt()
                ))
                .collect(Collectors.toList());
    }

    /**Convierte una entidad User a un DTO UserResponse */
    private UserResponse convertToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRoles(),
                user.getCreatedAt()
        );
    }
}
