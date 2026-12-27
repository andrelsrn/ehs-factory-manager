package com.fabrica.ehs.auth.repositorio;

import com.fabrica.ehs.auth.dominio.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepositorio extends JpaRepository<Usuario, UUID> {

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.setor WHERE u.email = :email AND u.ativo = true")
    Optional<Usuario> buscarAtivoPorEmail(@Param("email") String email);

    boolean existsByEmail(String email);
}