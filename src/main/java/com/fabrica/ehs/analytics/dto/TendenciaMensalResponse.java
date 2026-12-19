package com.fabrica.ehs.analytics.dto;

public record TendenciaMensalResponse(
        String mesReferencia,        // Ex: "2026-12"
        long acidentes,
        long quaseAcidentes,
        long diasPerdidos
) {}