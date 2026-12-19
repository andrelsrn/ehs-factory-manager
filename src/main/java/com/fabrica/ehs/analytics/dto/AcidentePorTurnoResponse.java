package com.fabrica.ehs.analytics.dto;

public record AcidentePorTurnoResponse(
        String turno,
        long totalAcidentes
) {}