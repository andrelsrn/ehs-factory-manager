package com.fabrica.ehs.seguranca.epi.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CadastrarEpiRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 20) String numeroCa,
        @NotNull LocalDate validadeCa,
        @NotNull @Min(1) Integer vidaUtilDias,
        @NotNull @Min(0) Integer quantidadeEstoque
) {}