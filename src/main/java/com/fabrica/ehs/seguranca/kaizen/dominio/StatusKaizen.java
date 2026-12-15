package com.fabrica.ehs.seguranca.kaizen.dominio;

public enum StatusKaizen {
    PENDING_REVIEW, // Aguardando avaliação da Engenharia de Segurança
    APPROVED,       // Aprovado para implantação
    IMPLEMENTED,    // Implantado e validado
    REJECTED        // Rejeitado
}