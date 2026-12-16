package com.fabrica.ehs.analytics.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardCompletoResponse(
        LocalDate dataInicioFiltro,
        LocalDate dataFimFiltro,
        IndicadoresGeraisResponse kpisGerais,
        List<AcidentePorParteCorpoResponse> acidentesPorParteCorpo,
        List<AcidentePorTempoCasaResponse> acidentesPorTempoCasa,
        List<AcidentePorSetorResponse> acidentesPorSetor
) {}