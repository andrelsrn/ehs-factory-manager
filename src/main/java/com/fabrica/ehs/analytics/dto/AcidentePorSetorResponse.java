package com.fabrica.ehs.analytics.dto;

import java.util.UUID;

public record AcidentePorSetorResponse(
        UUID setorId,
        String nomeSetor,
        Integer grauRisco,
        long totalAcidentes,
        long acidentesComAfastamento,
        long kaizensImplantados
) {}