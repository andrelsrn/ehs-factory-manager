package com.fabrica.ehs.seguranca.acidente.dto;

import com.fabrica.ehs.seguranca.acidente.dominio.*;

import java.time.LocalDateTime;
import java.util.UUID;

public record AcidenteResponse(
        UUID id,
        String numeroProtocolo,
        UUID colaboradorId,
        String nomeColaborador,
        String matriculaColaborador,
        UUID setorOcorrenciaId,
        String nomeSetorOcorrencia,
        LocalDateTime dataHoraOcorrencia,
        Integer diasCasaNoAcidente,
        TipoAcidente tipoAcidente,
        GravidadeAcidente gravidade,
        String parteCorpoAtingida,
        String grupoAnatomico,
        String numeroCat,
        String descricao,
        AnaliseHolistica analiseHolistica,
        StatusAcidente status
) {
    public static AcidenteResponse de(Acidente a) {
        return new AcidenteResponse(
                a.getId(),
                a.getNumeroProtocolo(),
                a.getColaborador().getId(),
                a.getColaborador().getNomeCompleto(),
                a.getColaborador().getMatricula(),
                a.getSetorOcorrencia().getId(),
                a.getSetorOcorrencia().getNome(),
                a.getDataHoraOcorrencia(),
                a.getDiasCasaNoAcidente(),
                a.getTipoAcidente(),
                a.getGravidade(),
                a.getParteCorpo() != null ? a.getParteCorpo().getNome() : null,
                a.getParteCorpo() != null ? a.getParteCorpo().getGrupoAnatomico() : null,
                a.getNumeroCat(),
                a.getDescricao(),
                a.getAnaliseHolistica(),
                a.getStatus()
        );
    }
}