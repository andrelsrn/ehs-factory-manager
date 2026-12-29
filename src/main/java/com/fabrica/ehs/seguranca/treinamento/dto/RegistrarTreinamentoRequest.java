package com.fabrica.ehs.seguranca.treinamento.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record RegistrarTreinamentoRequest(
        @NotNull UUID colaboradorId,
        @NotNull UUID treinamentoId,
        @NotNull LocalDate dataRealizacao,
        String nomeInstrutor,
        String urlCertificado
) {}