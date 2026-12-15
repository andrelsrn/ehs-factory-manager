package com.fabrica.ehs.seguranca.acidente.repositorio;

import com.fabrica.ehs.seguranca.acidente.dominio.Acidente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AcidenteRepositorio extends JpaRepository<Acidente, UUID> {

    @Query("""
        SELECT a FROM Acidente a
        JOIN FETCH a.colaborador c
        JOIN FETCH a.setorOcorrencia s
        LEFT JOIN FETCH a.parteCorpo p
        ORDER BY a.dataHoraOcorrencia DESC
    """)
    List<Acidente> listarTodosDetalhado();
}