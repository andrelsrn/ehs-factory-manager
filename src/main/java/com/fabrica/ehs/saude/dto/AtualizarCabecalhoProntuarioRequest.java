package com.fabrica.ehs.saude.dto;

import jakarta.validation.constraints.Size;

public record AtualizarCabecalhoProntuarioRequest(
        String alergias,
        @Size(max = 5) String tipoSanguineo,
        @Size(max = 150) String contatoEmergencia
) {}