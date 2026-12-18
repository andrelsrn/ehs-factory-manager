package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

public record EntradaProntuarioResponse(
        UUID id,
        UUID consultaId,
        UUID profissionalId,
        String nomeProfissional,
        String registroConselho,
        EspecialidadeMedica especialidade,
        TipoEntradaProntuario tipoEntrada,
        Map<String, Object> dadosEstruturados,
        ResultadoTriagem resultadoTriagem,
        String anotacoesConfidenciais,
        LocalDateTime criadoEm
) {
    public static EntradaProntuarioResponse de(EntradaProntuario e, boolean exibirSigilo) {
        String notas = null;
        if (exibirSigilo && e.getAnotacoesConfidenciais() != null) {
            notas = new String(Base64.getDecoder().decode(e.getAnotacoesConfidenciais()), StandardCharsets.UTF_8);
        } else if (!exibirSigilo && e.getAnotacoesConfidenciais() != null) {
            notas = "RESTRITO_LGPD";
        }
        return new EntradaProntuarioResponse(
                e.getId(),
                e.getConsulta() != null ? e.getConsulta().getId() : null,
                e.getProfissional().getId(),
                e.getProfissional().getNomeCompleto(),
                e.getProfissional().getRegistroConselho(),
                e.getEspecialidade(),
                e.getTipoEntrada(),
                e.getDadosEstruturados(),
                e.getResultadoTriagem(),
                notas,
                e.getCriadoEm()
        );
    }
}