package com.fabrica.ehs.seguranca.epi.dto;

import com.fabrica.ehs.seguranca.epi.dominio.EntregaEpi;
import com.fabrica.ehs.seguranca.epi.dominio.MotivoEntregaEpi;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record EntregaEpiResponse(
        UUID id,
        UUID colaboradorId,
        String nomeColaborador,
        String matriculaColaborador,
        UUID epiId,
        String nomeEpi,
        String numeroCa,
        Integer quantidade,
        LocalDateTime dataEntrega,
        LocalDate dataPrevistaTroca,
        MotivoEntregaEpi motivoEntrega,
        String hashAssinaturaDigital
) {
    public static EntregaEpiResponse de(EntregaEpi e) {
        return new EntregaEpiResponse(
                e.getId(),
                e.getColaborador().getId(),
                e.getColaborador().getNomeCompleto(),
                e.getColaborador().getMatricula(),
                e.getEpi().getId(),
                e.getEpi().getNome(),
                e.getEpi().getNumeroCa(),
                e.getQuantidade(),
                e.getDataEntrega(),
                e.getDataPrevistaTroca(),
                e.getMotivoEntrega(),
                e.getHashAssinaturaDigital()
        );
    }
}