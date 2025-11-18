package com.notasprivadas.repository;

import com.notasprivadas.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**Repositorio para operaciones de persistencia de la entidad Note.*/
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    /**Busca todas las notas pertenecientes a un usuario específico.*/
    List<Note> findByUserId(Long userId);

    /**Busca una nota por su ID verificando que pertenezca al usuario especificado.*/
    Optional<Note> findByIdAndUserId(Long id, Long userId);
}
