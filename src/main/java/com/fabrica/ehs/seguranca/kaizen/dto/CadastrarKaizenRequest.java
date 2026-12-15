package com.fabrica.ehs.seguranca.kaizen.dto;

import com.fabrica.ehs.seguranca.kaizen.dominio.CategoriaKaizen;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CadastrarKaizenRequest(
        @NotBlank @Size(max = 150) String titulo,
        @NotNull UUID autorId,
        @NotNull UUID setorId,
        @NotNull CategoriaKaizen categoria,
        @Min(1) @Max(15) Integer pontuacaoErgonomicaAntes,
        String urlImagemAntes,
        @NotBlank String descricaoProblema,
        @NotBlank String solucaoImplementada
) {}