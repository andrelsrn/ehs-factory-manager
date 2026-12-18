package com.fabrica.ehs.saude.dto;

import com.fabrica.ehs.rh.dominio.StatusColaborador;

import java.util.List;
import java.util.UUID;

public record ProntuarioCompletoResponse(
        UUID prontuarioId,
        UUID colaboradorId,
        String nomeCompleto,
        String matricula,
        String cargo,
        String nomeSetor,
        StatusColaborador status,
        String alergias,
        String tipoSanguineo,
        String contatoEmergencia,
        List<EntradaProntuarioResponse> entradas
) {}