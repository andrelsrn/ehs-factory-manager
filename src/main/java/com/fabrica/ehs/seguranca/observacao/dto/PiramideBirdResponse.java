package com.fabrica.ehs.seguranca.observacao.dto;

public record PiramideBirdResponse(
        long acidentesComAfastamentoEFatais,
        long acidentesSemAfastamento,
        long quaseAcidentes,
        long condicoesInseguras,
        long comportamentosInseguros,
        long totalBaseDesvios
) {}