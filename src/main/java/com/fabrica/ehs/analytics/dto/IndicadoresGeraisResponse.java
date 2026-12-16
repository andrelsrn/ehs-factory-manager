package com.fabrica.ehs.analytics.dto;

public record IndicadoresGeraisResponse(
        long colaboradoresAtivos,
        long colaboradoresAfastados,
        long totalAcidentesTipicosETrajeto,
        long totalQuaseAcidentes,
        long acidentesComAfastamento,
        long kaizensImplantados,
        long episVencendoEm15Dias,
        long totalDiasPerdidosAfastamento,
        long encaminhamentosInss
) {}
