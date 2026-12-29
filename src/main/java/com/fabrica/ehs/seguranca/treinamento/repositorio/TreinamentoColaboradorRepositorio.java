package com.fabrica.ehs.seguranca.treinamento.repositorio;

import com.fabrica.ehs.seguranca.treinamento.dominio.TreinamentoColaborador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TreinamentoColaboradorRepositorio extends JpaRepository<TreinamentoColaborador, UUID> {

    @Query("""
        SELECT t FROM TreinamentoColaborador t
        JOIN FETCH t.treinamento
        JOIN FETCH t.colaborador c
        JOIN FETCH c.setor
        WHERE c.id = :colaboradorId
        ORDER BY t.dataVencimento ASC
    """)
    List<TreinamentoColaborador> listarPorColaborador(@Param("colaboradorId") UUID colaboradorId);
}