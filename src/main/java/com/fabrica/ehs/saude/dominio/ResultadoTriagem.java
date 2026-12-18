package com.fabrica.ehs.saude.dominio;

public enum ResultadoTriagem {
    APPROVED,   // Passou / Normal / Apto
    RESTRICTED, // Apto com restrições / observações
    FAILED,     // Não passou / Alterado
    RETEST      // Reavaliar / Repetir exame
}