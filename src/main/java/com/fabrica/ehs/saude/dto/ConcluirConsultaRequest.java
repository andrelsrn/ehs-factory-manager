package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.ResultadoAso;
import jakarta.validation.constraints.NotNull;

public record ConcluirConsultaRequest(
        @NotNull ResultadoAso resultadoAso,
        String anotacoesClinicas
) {}