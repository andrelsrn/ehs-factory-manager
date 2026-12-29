package com.fabrica.ehs.seguranca.treinamento.dto;

import jakarta.validation.constraints.*;

public record CadastrarCatalogoTreinamentoRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 20) String codigoNr,
        @NotNull @Min(1) Integer validadeMeses,
        @NotNull @Min(1) Integer cargaHorariaHoras
) {}
