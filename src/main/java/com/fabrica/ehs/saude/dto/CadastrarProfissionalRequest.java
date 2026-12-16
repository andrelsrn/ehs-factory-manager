package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.EspecialidadeMedica;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastrarProfissionalRequest(
        @NotBlank @Size(max = 150) String nomeCompleto,
        @NotBlank @Size(max = 30) String registroConselho,
        @NotNull EspecialidadeMedica especialidade
) {}