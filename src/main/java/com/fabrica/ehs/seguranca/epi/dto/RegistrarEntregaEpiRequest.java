package com.fabrica.ehs.seguranca.epi.dto;

import com.fabrica.ehs.seguranca.epi.dominio.MotivoEntregaEpi;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record RegistrarEntregaEpiRequest(
        @NotNull UUID colaboradorId,
        @NotNull UUID epiId,
        @NotNull @Min(1) Integer quantidade,
        @NotNull MotivoEntregaEpi motivoEntrega,
        @NotBlank(message = "Token/PIN de assinatura do colaborador é obrigatório") String tokenAssinaturaColaborador
) {}