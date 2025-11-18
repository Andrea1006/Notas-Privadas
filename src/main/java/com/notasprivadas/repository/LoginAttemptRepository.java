package com.notasprivadas.repository;

import com.notasprivadas.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**Repositorio para operaciones de persistencia de la entidad LoginAttempt. */
@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    /**Busca el registro de intentos de login para un email específico.*/
    Optional<LoginAttempt> findByEmail(String email);

    /**Elimina el registro de intentos de login para un email específico.*/
    void deleteByEmail(String email);
}
