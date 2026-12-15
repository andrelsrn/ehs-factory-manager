package com.fabrica.ehs.seguranca.acidente.dto;

import com.fabrica.ehs.seguranca.acidente.dominio.StatusAcidente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record AtualizarAnaliseHolisticaRequest(
        @NotBlank String categoriaCausaRaiz,
        @NotEmpty List<String> cincoPorques,
        Map<String, String> ishikawa,
        @NotBlank String resumoAcoesCorretivas,
        StatusAcidente novoStatus
) {}