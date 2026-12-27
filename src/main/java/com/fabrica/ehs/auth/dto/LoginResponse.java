package com.fabrica.ehs.auth.dto;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import java.util.UUID;

public record LoginResponse(
        String token,
        UUID id,
        String nomeCompleto,
        String email,
        PapelUsuario papel,
        UUID setorId,
        String nomeSetor
) {}