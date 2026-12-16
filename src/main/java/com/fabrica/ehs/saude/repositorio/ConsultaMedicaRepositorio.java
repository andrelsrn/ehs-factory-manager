package com.fabrica.ehs.saude.repositorio;

import com.fabrica.ehs.saude.dominio.ConsultaMedica;
import com.fabrica.ehs.saude.dominio.StatusConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}