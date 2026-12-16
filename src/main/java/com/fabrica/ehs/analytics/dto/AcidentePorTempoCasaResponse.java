package com.fabrica.ehs.analytics.dto;

public record AcidentePorTempoCasaResponse(
        String faixaTempoCasa,
        long quantidadeAcidentes,
        double percentual
) {}