package com.fabrica.ehs.rh.dto;

import com.fabrica.ehs.rh.dominio.StatusColaborador;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public record AtualizarColaboradorRequest(
        @NotBlank(message = "Nome completo é obrigatório") @Size(max = 150) String nomeCompleto,
        @NotNull(message = "Data de admissão é obrigatória") @PastOrPresent LocalDate dataAdmissao,
        @NotBlank(message = "Cargo é obrigatório") @Size(max = 100) String cargo,
        @NotBlank(message = "Turno é obrigatório") @Size(max = 30) String turno,
        @NotNull(message = "Setor é obrigatório") UUID setorId,
        @NotNull(message = "Status é obrigatório") StatusColaborador status
) {}