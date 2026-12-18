package com.fabrica.ehs.rh.dominio;

public enum StatusColaborador {
    ACTIVE,
    ON_LEAVE,
    TERMINATED,
    PRE_ADMISSION,    // Candidato aguardando ASO Admissional (sem matrícula)
    UNFIT_ADMISSION   // Inapto na admissão (permanece sem matrícula)
}