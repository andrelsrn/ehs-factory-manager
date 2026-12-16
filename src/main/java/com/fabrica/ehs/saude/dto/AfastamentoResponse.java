package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.Afastamento;

import java.time.LocalDate;
import java.util.UUID;

public record AfastamentoResponse(
        UUID id,
        UUID colaboradorId,
        String nomeColaborador,
        String setorColaborador,
        UUID acidenteId,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer totalDias,
        String codigoCid10,
        boolean encaminhamentoInss
) {
    public static AfastamentoResponse de(Afastamento a, boolean exibirCidSigiloso) {
        boolean inss = a.getEncaminhamentoInss() != null ? a.getEncaminhamentoInss() : a.getTotalDias() > 15;
        return new AfastamentoResponse(
                a.getId(),
                a.getColaborador().getId(),
                a.getColaborador().getNomeCompleto(),
                a.getColaborador().getSetor().getNome(),
                a.getAcidente() != null ? a.getAcidente().getId() : null,
                a.getDataInicio(),
                a.getDataFim(),
                a.getTotalDias(),
                exibirCidSigiloso ? a.getCodigoCid10() : "RESTRITO_LGPD",
                inss
        );
    }
}