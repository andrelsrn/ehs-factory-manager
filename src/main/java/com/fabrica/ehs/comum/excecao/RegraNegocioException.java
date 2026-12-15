package com.fabrica.ehs.comum.excecao;

import lombok.Getter;

@Getter
public class RegraNegocioException extends RuntimeException {
    private final String codigo;

    public RegraNegocioException(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }
}