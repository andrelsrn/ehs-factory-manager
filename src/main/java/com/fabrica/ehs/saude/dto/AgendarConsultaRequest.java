package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.saude.dominio.TipoConsulta;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgendarConsultaRequest(
        @NotNull UUID colaboradorId,
        @NotNull UUID medicoId,
        @NotNull TipoConsulta tipoConsulta,
        @NotNull @Future LocalDateTime agendadaPara
) {}