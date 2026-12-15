package com.fabrica.ehs.seguranca.acidente.dto;

import com.fabrica.ehs.seguranca.acidente.dominio.GravidadeAcidente;
import com.fabrica.ehs.seguranca.acidente.dominio.TipoAcidente;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.UUID;

public record RegistrarAcidenteRequest(
        @NotNull UUID colaboradorId,
        @NotNull UUID setorOcorrenciaId,
        @NotNull @PastOrPresent LocalDateTime dataHoraOcorrencia,
        @NotNull TipoAcidente tipoAcidente,
        @NotNull GravidadeAcidente gravidade,
        UUID parteCorpoId,
        @Size(max = 30) String numeroCat,
        @NotBlank String descricao
) {}