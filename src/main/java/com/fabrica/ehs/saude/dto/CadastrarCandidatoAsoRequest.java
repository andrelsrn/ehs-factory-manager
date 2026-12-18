package com.fabrica.ehs.saude.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CadastrarCandidatoAsoRequest(
        @NotBlank @Size(max = 150) String nomeCompleto,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos numéricos") String cpf,
        @NotBlank @Size(max = 100) String cargo,
        @NotBlank @Size(max = 30) String turno,
        @NotNull UUID setorId,
        LocalDate dataAdmissaoPrevista,
        UUID medicoId,
        @Future LocalDateTime agendadaPara
) {}