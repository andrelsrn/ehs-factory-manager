package com.fabrica.ehs.seguranca.kaizen.repositorio;

import com.fabrica.ehs.seguranca.kaizen.dominio.KaizenSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface KaizenSegurancaRepositorio extends JpaRepository<KaizenSeguranca, UUID> {

    @Query("""
        SELECT k FROM KaizenSeguranca k
        JOIN FETCH k.autor
        JOIN FETCH k.setor
        ORDER BY k.criadoEm DESC
    """)
    List<KaizenSeguranca> listarTodosDetalhado();
}