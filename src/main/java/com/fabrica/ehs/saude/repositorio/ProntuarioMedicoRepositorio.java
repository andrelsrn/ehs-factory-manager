package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.ProntuarioMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProntuarioMedicoRepositorio extends JpaRepository<ProntuarioMedico, UUID> {
    Optional<ProntuarioMedico> findByColaboradorId(UUID colaboradorId);
}