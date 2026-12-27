package com.fabrica.ehs.auth.dto;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import java.util.UUID;

public record UsuarioAutenticado(
        UUID id,
        String email,
        PapelUsuario papel,
        UUID setorId
) {}