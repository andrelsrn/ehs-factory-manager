package com.fabrica.ehs.analytics.dto;

public record AcidentePorParteCorpoResponse(
        String parteCorpo,
        String grupoAnatomico,
        long quantidadeAcidentes,
        double percentual
) {}