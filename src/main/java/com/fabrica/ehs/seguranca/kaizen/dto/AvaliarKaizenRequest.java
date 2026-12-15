package com.fabrica.ehs.seguranca.kaizen.dto;

import com.fabrica.ehs.seguranca.kaizen.dominio.StatusKaizen;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AvaliarKaizenRequest(
        @NotNull StatusKaizen status,
        @Min(1) @Max(15) Integer pontuacaoErgonomicaDepois,
        String urlImagemDepois
) {}