package com.fabrica.ehs.analytics.dto;

import java.time.LocalDateTime;

public record ResumoOperacionalSstResponse(
        Long diasSemAcidenteComAfastamento, // null se nunca houve acidente c/ afastamento
        LocalDateTime ultimoAcidenteComAfastamento,
        long atendimentosHoje,
        double razaoQuaseAcidentePorAcidente,
        long pontosRiscoErgonomicoReduzidos
) {}