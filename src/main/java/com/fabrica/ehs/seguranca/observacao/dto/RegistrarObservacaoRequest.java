package com.fabrica.ehs.seguranca.observacao.dto;

import com.fabrica.ehs.seguranca.observacao.dominio.TipoObservacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegistrarObservacaoRequest(
        @NotBlank @Size(max = 150) String nomeReportante,
        @NotBlank @Size(max = 30) String matriculaReportante,
        @NotNull UUID setorTrabalhoId,
        @NotNull UUID setorOcorrenciaId,
        @NotNull TipoObservacao tipoObservacao,
        @NotBlank @Size(max = 150) String itemSelecionado,
        String detalhes
) {}