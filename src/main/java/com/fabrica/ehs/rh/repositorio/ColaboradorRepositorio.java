package com.fabrica.ehs.rh.repositorio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ColaboradorRepositorio extends JpaRepository<Colaborador, UUID> {
    boolean existsByMatriculaOrCpf(String matricula, String cpf);
    Optional<Colaborador> findByMatricula(String matricula);
}