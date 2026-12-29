package com.fabrica.ehs.seguranca.treinamento.dto;

import com.fabrica.ehs.seguranca.treinamento.dominio.StatusTreinamento;
import java.time.LocalDate;
import java.util.UUID;

public record ItemCarteirinhaResponse(
        UUID id,
        String codigoNr,
        String nomeTreinamento,
        Integer cargaHorariaHoras,
        LocalDate dataRealizacao,
        LocalDate dataVencimento,
        String nomeInstrutor,
        String urlCertificado,
        StatusTreinamento status
) {}