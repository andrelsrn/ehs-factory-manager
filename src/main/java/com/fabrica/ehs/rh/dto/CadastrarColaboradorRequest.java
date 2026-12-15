package com.fabrica.ehs.rh.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public record CadastrarColaboradorRequest(
        @NotBlank(message = "Matrícula é obrigatória") @Size(max = 20) String matricula,
        @NotBlank(message = "Nome completo é obrigatório") @Size(max = 150) String nomeCompleto,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos numéricos") String cpf,
        @NotNull(message = "Data de admissão é obrigatória") @PastOrPresent LocalDate dataAdmissao,
        @NotBlank(message = "Cargo é obrigatório") @Size(max = 100) String cargo,
        @NotBlank(message = "Turno é obrigatório") @Size(max = 30) String turno,
        @NotNull(message = "Setor é obrigatório") UUID setorId
) {}