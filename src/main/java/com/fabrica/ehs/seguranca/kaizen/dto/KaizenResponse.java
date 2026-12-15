package com.fabrica.ehs.seguranca.kaizen.dto;

import com.fabrica.ehs.seguranca.kaizen.dominio.CategoriaKaizen;
import com.fabrica.ehs.seguranca.kaizen.dominio.KaizenSeguranca;
import com.fabrica.ehs.seguranca.kaizen.dominio.StatusKaizen;

import java.time.LocalDateTime;
import java.util.UUID;

public record KaizenResponse(
        UUID id,
        String titulo,
        String nomeAutor,
        UUID setorId,
        String nomeSetor,
        CategoriaKaizen categoria,
        Integer pontuacaoErgonomicaAntes,
        Integer pontuacaoErgonomicaDepois,
        Integer reducaoRiscoErgonomico,
        String urlImagemAntes,
        String urlImagemDepois,
        String descricaoProblema,
        String solucaoImplementada,
        StatusKaizen status,
        LocalDateTime criadoEm
) {
    public static KaizenResponse de(KaizenSeguranca k) {
        return new KaizenResponse(
                k.getId(),
                k.getTitulo(),
                k.getAutor().getNomeCompleto(),
                k.getSetor().getId(),
                k.getSetor().getNome(),
                k.getCategoria(),
                k.getPontuacaoErgonomicaAntes(),
                k.getPontuacaoErgonomicaDepois(),
                k.calcularReducaoRiscoErgonomico(),
                k.getUrlImagemAntes(),
                k.getUrlImagemDepois(),
                k.getDescricaoProblema(),
                k.getSolucaoImplementada(),
                k.getStatus(),
                k.getCriadoEm()
        );
    }
}