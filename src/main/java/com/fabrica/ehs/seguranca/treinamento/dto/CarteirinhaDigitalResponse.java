package com.fabrica.ehs.seguranca.treinamento.dto;

import java.util.List;
import java.util.UUID;

public record CarteirinhaDigitalResponse(
        UUID colaboradorId,
        String nomeCompleto,
        String matricula,
        String cargo,
        String nomeSetor,
        List<ItemCarteirinhaResponse> treinamentos
) {}