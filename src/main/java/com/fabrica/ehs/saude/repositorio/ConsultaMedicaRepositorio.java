package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.ConsultaMedica;
import com.fabrica.ehs.saude.dominio.StatusConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ConsultaMedicaRepositorio extends JpaRepository<ConsultaMedica, UUID> {

    boolean existsByMedicoIdAndAgendadaParaAndStatus(UUID medicoId, LocalDateTime agendadaPara, StatusConsulta status);

    @Query("""
        SELECT c FROM ConsultaMedica c
        JOIN FETCH c.colaborador
        JOIN FETCH c.medico
        ORDER BY c.agendadaPara DESC
    """)
    List<ConsultaMedica> listarTodasDetalhado();

    @Query("""
    SELECT c FROM ConsultaMedica c
    JOIN FETCH c.colaborador col
    JOIN FETCH col.setor
    WHERE c.status = 'COMPLETED'
      AND c.dataVencimento IS NOT NULL
      AND c.dataVencimento <= :limite
    ORDER BY c.dataVencimento ASC
""")
    List<ConsultaMedica> buscarAsosVencidosOuAVencer(@Param("limite") LocalDate limite);
}