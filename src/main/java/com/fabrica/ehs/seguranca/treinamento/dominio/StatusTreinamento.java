package com.fabrica.ehs.seguranca.treinamento.dominio;

public enum StatusTreinamento {
    VALID,    // Válido (> 30 dias para vencer)
    EXPIRING, // A vencer (<= 30 dias)
    EXPIRED   // Vencido
}