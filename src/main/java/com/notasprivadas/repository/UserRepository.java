package com.notasprivadas.repository;

import com.notasprivadas.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**Repositorio para operaciones de persistencia de la entidad User.*/
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**Busca un usuario por su email.
     * El email es único en el sistema y se utiliza como username para autenticación.*/
    Optional<User> findByEmail(String email);

    /**Verifica si existe un usuario con el email especificado.*/
    boolean existsByEmail(String email);
}
