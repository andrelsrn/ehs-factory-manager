package com.fabrica.ehs.seguranca.observacao.dominio;

public enum StatusObservacao {
    OPEN,       // Aberta / Aguardando análise
    IN_ACTION,  // Em tratativa / Plano de ação
    RESOLVED,   // Resolvida
    DISMISSED   // Descartada / Duplicada
}