package com.fabrica.ehs.saude.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record RegistrarAfastamentoRequest(
        @NotNull UUID colaboradorId,
        UUID acidenteId,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataFim,
        @Size(max = 10) String codigoCid10
) {}