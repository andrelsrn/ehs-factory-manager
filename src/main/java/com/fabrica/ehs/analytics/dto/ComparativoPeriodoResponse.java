package com.fabrica.ehs.analytics.dto;

public record ComparativoPeriodoResponse(
        long acidentesPeriodoAnterior,
        long variacaoAcidentes,      // positivo = piorou, negativo = melhorou
        long diasPerdidosAnterior,
        long variacaoDiasPerdidos
) {}