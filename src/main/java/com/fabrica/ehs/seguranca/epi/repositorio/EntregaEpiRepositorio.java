package com.fabrica.ehs.seguranca.epi.repositorio;

import com.fabrica.ehs.seguranca.epi.dominio.EntregaEpi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EntregaEpiRepositorio extends JpaRepository<EntregaEpi, UUID> {

    @Query("""
        SELECT e FROM EntregaEpi e
        JOIN FETCH e.colaborador c
        JOIN FETCH e.epi epi
        WHERE e.dataPrevistaTroca <= :dataLimite
        ORDER BY e.dataPrevistaTroca ASC
    """)
    List<EntregaEpi> buscarVencendoAte(LocalDate dataLimite);

    List<EntregaEpi> findByColaboradorIdOrderByDataEntregaDesc(UUID colaboradorId);
}