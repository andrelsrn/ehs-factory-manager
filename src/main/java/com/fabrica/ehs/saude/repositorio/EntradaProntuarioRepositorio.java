package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.EntradaProntuario;
import com.fabrica.ehs.saude.dominio.EspecialidadeMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EntradaProntuarioRepositorio extends JpaRepository<EntradaProntuario, UUID> {

    @Query("""
        SELECT e FROM EntradaProntuario e
        JOIN FETCH e.profissional
        LEFT JOIN FETCH e.consulta
        WHERE e.prontuario.id = :prontuarioId
          AND (:especialidade IS NULL OR e.especialidade = :especialidade)
        ORDER BY e.criadoEm DESC
    """)
    List<EntradaProntuario> listarPorProntuario(
            @Param("prontuarioId") UUID prontuarioId,
            @Param("especialidade") EspecialidadeMedica especialidade
    );
}