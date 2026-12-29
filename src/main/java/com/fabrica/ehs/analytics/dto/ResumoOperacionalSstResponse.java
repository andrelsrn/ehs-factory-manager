package com.fabrica.ehs.analytics.dto;

import java.time.LocalDateTime;

public record ResumoOperacionalSstResponse(
        Long diasSemAcidenteComAfastamento, // null se nunca houve acidente c/ afastamento
        LocalDateTime ultimoAcidenteComAfastamento,
        Long atendimentosHoje, // null se o usuário não for do papel SAUDE
        double razaoQuaseAcidentePorAcidente,
        long pontosRiscoErgonomicoReduzidos
) {}