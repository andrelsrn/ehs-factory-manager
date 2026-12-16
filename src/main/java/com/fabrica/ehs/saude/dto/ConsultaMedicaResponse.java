package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.*;

import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultaMedicaResponse(
        UUID id,
        UUID colaboradorId,
        String nomeColaborador,
        UUID medicoId,
        String nomeMedico,
        EspecialidadeMedica especialidade,
        TipoConsulta tipoConsulta,
        LocalDateTime agendadaPara,
        ResultadoAso resultadoAso,
        StatusConsulta status
) {
    public static ConsultaMedicaResponse de(ConsultaMedica c) {
        return new ConsultaMedicaResponse(
                c.getId(),
                c.getColaborador().getId(),
                c.getColaborador().getNomeCompleto(),
                c.getMedico().getId(),
                c.getMedico().getNomeCompleto(),
                c.getMedico().getEspecialidade(),
                c.getTipoConsulta(),
                c.getAgendadaPara(),
                c.getResultadoAso(),
                c.getStatus()
        );
    }
}