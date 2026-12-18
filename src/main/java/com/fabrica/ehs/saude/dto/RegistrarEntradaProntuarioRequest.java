package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.EspecialidadeMedica;
import com.fabrica.ehs.saude.dominio.ResultadoTriagem;
import com.fabrica.ehs.saude.dominio.TipoEntradaProntuario;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record RegistrarEntradaProntuarioRequest(
        UUID consultaId,
        @NotNull UUID profissionalId,
        @NotNull EspecialidadeMedica especialidade,
        @NotNull TipoEntradaProntuario tipoEntrada,
        @NotNull Map<String, Object> dadosEstruturados,
        ResultadoTriagem resultadoTriagem,
        String anotacoesConfidenciais
) {}