package com.fabrica.ehs.auth.dominio;

public enum PapelUsuario {
    SEGURANCA,   // Técnico, coordenador e gerente (tudo, menos CID/prontuário)
    SAUDE,       // Prontuário, ASO, afastamento e CID
    SUPERVISOR   // Só a própria área (setor): trata observação e investiga acidente
}