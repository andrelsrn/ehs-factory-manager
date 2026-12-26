package com.fabrica.ehs.seguranca.observacao.dto;

import com.fabrica.ehs.seguranca.observacao.dominio.ObservacaoSeguranca;
import com.fabrica.ehs.seguranca.observacao.dominio.StatusObservacao;
import com.fabrica.ehs.seguranca.observacao.dominio.TipoObservacao;

import java.time.LocalDateTime;
import java.util.UUID;

public record ObservacaoResponse(
        UUID id,
        String numeroProtocolo,
        String nomeReportante,
        String matriculaReportante,
        UUID setorTrabalhoId,
        String nomeSetorTrabalho,
        UUID setorOcorrenciaId,
        String nomeSetorOcorrencia,
        TipoObservacao tipoObservacao,
        String itemSelecionado,
        String detalhes,
        StatusObservacao status,
        String acaoTomada,
        LocalDateTime criadoEm,
        LocalDateTime resolvidoEm
) {
    public static ObservacaoResponse de(ObservacaoSeguranca o) {
        return new ObservacaoResponse(
                o.getId(),
                o.getNumeroProtocolo(),
                o.getNomeReportante(),
                o.getMatriculaReportante(),
                o.getSetorTrabalho().getId(),
                o.getSetorTrabalho().getNome(),
                o.getSetorOcorrencia().getId(),
                o.getSetorOcorrencia().getNome(),
                o.getTipoObservacao(),
                o.getItemSelecionado(),
                o.getDetalhes(),
                o.getStatus(),
                o.getAcaoTomada(),
                o.getCriadoEm(),
                o.getResolvidoEm()
        );
    }
}