package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.Afastamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AfastamentoRepositorio extends JpaRepository<Afastamento, UUID> {

    @Query("""
        SELECT a FROM Afastamento a
        JOIN FETCH a.colaborador col
        JOIN FETCH col.setor
        LEFT JOIN FETCH a.acidente
        ORDER BY a.dataInicio DESC
    """)
    List<Afastamento> listarTodosDetalhado();
}