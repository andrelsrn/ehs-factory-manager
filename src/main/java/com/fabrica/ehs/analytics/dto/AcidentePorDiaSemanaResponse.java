package com.fabrica.ehs.analytics.dto;

public record AcidentePorDiaSemanaResponse(
        int numeroDia,               // 0 = Domingo ... 6 = Sábado
        String diaSemana,            // Ex: "Seg", "Ter"
        long totalAcidentes
) {}