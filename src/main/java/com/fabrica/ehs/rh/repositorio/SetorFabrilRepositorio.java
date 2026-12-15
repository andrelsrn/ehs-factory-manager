package com.fabrica.ehs.rh.repositorio;

import com.fabrica.ehs.rh.dominio.SetorFabril;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SetorFabrilRepositorio extends JpaRepository<SetorFabril, UUID> {
    List<SetorFabril> findByAtivoTrueOrderByNomeAsc();
}