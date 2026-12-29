package com.fabrica.ehs.rh.repositorio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ColaboradorRepositorio extends JpaRepository<Colaborador, UUID> {
    boolean existsByMatriculaOrCpf(String matricula, String cpf);
    Optional<Colaborador> findByMatricula(String matricula);

    @Query(value = "SELECT nextval('seq_employee_matricula')", nativeQuery = true)
    Long proximoNumeroMatricula();

    Page<Colaborador> findBySetorId(UUID setorId, Pageable pageable);
}