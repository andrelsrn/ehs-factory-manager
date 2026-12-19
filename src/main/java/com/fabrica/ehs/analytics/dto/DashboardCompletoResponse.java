package com.fabrica.ehs.analytics.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardCompletoResponse(
        LocalDate dataInicioFiltro,
        LocalDate dataFimFiltro,
        IndicadoresGeraisResponse kpisGerais,
        ResumoOperacionalSstResponse resumoOperacional,
        ComparativoPeriodoResponse comparativoPeriodoAnterior,
        List<AcidentePorParteCorpoResponse> acidentesPorParteCorpo,
        List<AcidentePorTempoCasaResponse> acidentesPorTempoCasa,
        List<AcidentePorSetorResponse> acidentesPorSetor,
        List<TendenciaMensalResponse> tendenciaMensal,
        List<AcidentePorDiaSemanaResponse> acidentesPorDiaSemana,
        List<AcidentePorTurnoResponse> acidentesPorTurno
) {}