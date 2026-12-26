package com.fabrica.ehs.seguranca.observacao.repositorio;

import com.fabrica.ehs.seguranca.observacao.dominio.ObservacaoSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ObservacaoRepositorio extends JpaRepository<ObservacaoSeguranca, UUID> {

    @Query("""
        SELECT o FROM ObservacaoSeguranca o
        JOIN FETCH o.setorTrabalho
        JOIN FETCH o.setorOcorrencia
        ORDER BY o.criadoEm DESC
    """)
    List<ObservacaoSeguranca> listarTodasDetalhado();

    @Query(value = """
        SELECT
            (SELECT COUNT(*) FROM incidents
              WHERE severity IN ('WITH_LEAVE', 'FATAL')
                AND occurrence_datetime BETWEEN :inicio AND :fim) AS graves_afastamento,
            (SELECT COUNT(*) FROM incidents
              WHERE severity = 'WITHOUT_LEAVE'
                AND incident_type <> 'NEAR_MISS'
                AND occurrence_datetime BETWEEN :inicio AND :fim) AS sem_afastamento,
            (SELECT COUNT(*) FROM incidents
              WHERE incident_type = 'NEAR_MISS'
                AND occurrence_datetime BETWEEN :inicio AND :fim) AS quase_acidentes,
            (SELECT COUNT(*) FROM safety_observations
              WHERE observation_type = 'UNSAFE_CONDITION'
                AND created_at BETWEEN :inicio AND :fim) AS condicoes_inseguras,
            (SELECT COUNT(*) FROM safety_observations
              WHERE observation_type = 'UNSAFE_ACT'
                AND created_at BETWEEN :inicio AND :fim) AS comportamentos_inseguros
    """, nativeQuery = true)
    List<Object[]> buscarDadosPiramideBird(LocalDateTime inicio, LocalDateTime fim);
}