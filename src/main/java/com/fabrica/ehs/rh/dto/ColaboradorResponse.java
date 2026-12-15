package com.fabrica.ehs.rh.dto;

import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.StatusColaborador;

import java.time.LocalDate;
import java.util.UUID;

public record ColaboradorResponse(
        UUID id,
        String matricula,
        String nomeCompleto,
        LocalDate dataAdmissao,
        int diasDeCasaAtuais,
        String cargo,
        String turno,
        UUID setorId,
        String nomeSetor,
        StatusColaborador status
) {
    public static ColaboradorResponse de(Colaborador c) {
        return new ColaboradorResponse(
                c.getId(),
                c.getMatricula(),
                c.getNomeCompleto(),
                c.getDataAdmissao(),
                c.calcularDiasDeCasaEm(LocalDate.now()),
                c.getCargo(),
                c.getTurno(),
                c.getSetor().getId(),
                c.getSetor().getNome(),
                c.getStatus()
        );
    }
}