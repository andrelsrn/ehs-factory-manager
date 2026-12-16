package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.ProfissionalSaude;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProfissionalSaudeRepositorio extends JpaRepository<ProfissionalSaude, UUID> {
    boolean existsByRegistroConselho(String registroConselho);
    List<ProfissionalSaude> findByAtivoTrueOrderByNomeCompletoAsc();
}