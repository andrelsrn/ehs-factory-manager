package com.fabrica.ehs.seguranca.observacao.dto;

import com.fabrica.ehs.seguranca.observacao.dominio.StatusObservacao;
import jakarta.validation.constraints.NotNull;

public record TratarObservacaoRequest(
        @NotNull StatusObservacao status,
        String acaoTomada
) {}