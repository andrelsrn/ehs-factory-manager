package com.fabrica.ehs.analytics.servico;

import com.fabrica.ehs.analytics.dto.*;
import com.fabrica.ehs.analytics.repositorio.DashboardRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardServico {

    private final DashboardRepositorio dashboardRepositorio;

    @Transactional(readOnly = true)
    public DashboardCompletoResponse gerarDashboard(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate inicioEfetivo = dataInicio != null ? dataInicio : LocalDate.now().withDayOfYear(1);
        LocalDate fimEfetivo = dataFim != null ? dataFim : LocalDate.now();

        LocalDateTime inicioDateTime = inicioEfetivo.atStartOfDay();
        LocalDateTime fimDateTime = fimEfetivo.atTime(LocalTime.MAX);

        Object[] kpisRaw = dashboardRepositorio.buscarKpisGerais(inicioDateTime, fimDateTime, inicioEfetivo, fimEfetivo);
        IndicadoresGeraisResponse kpis = new IndicadoresGeraisResponse(
                ((Number) kpisRaw[0]).longValue(),
                ((Number) kpisRaw[1]).longValue(),
                ((Number) kpisRaw[2]).longValue(),
                ((Number) kpisRaw[3]).longValue(),
                ((Number) kpisRaw[4]).longValue(),
                ((Number) kpisRaw[5]).longValue(),
                ((Number) kpisRaw[6]).longValue(),
                ((Number) kpisRaw[7]).longValue(),
                ((Number) kpisRaw[8]).longValue()
        );

        long totalAcidentes = kpis.totalAcidentesTipicosETrajeto();

        List<AcidentePorParteCorpoResponse> porParteCorpo = dashboardRepositorio
                .buscarAcidentesPorParteCorpo(inicioDateTime, fimDateTime).stream()
                .map(row -> {
                    long qtd = ((Number) row[2]).longValue();
                    double pct = totalAcidentes > 0 ? Math.round((qtd * 1000.0) / totalAcidentes) / 10.0 : 0.0;
                    return new AcidentePorParteCorpoResponse(
                            (String) row[0],
                            (String) row[1],
                            qtd,
                            pct
                    );
                })
                .toList();

        List<AcidentePorTempoCasaResponse> porTempoCasa = dashboardRepositorio
                .buscarAcidentesPorTempoCasa(inicioDateTime, fimDateTime).stream()
                .map(row -> {
                    long qtd = ((Number) row[1]).longValue();
                    double pct = totalAcidentes > 0 ? Math.round((qtd * 1000.0) / totalAcidentes) / 10.0 : 0.0;
                    return new AcidentePorTempoCasaResponse(
                            (String) row[0],
                            qtd,
                            pct
                    );
                })
                .toList();

        List<AcidentePorSetorResponse> porSetor = dashboardRepositorio
                .buscarAcidentesPorSetor(inicioDateTime, fimDateTime).stream()
                .map(row -> new AcidentePorSetorResponse(
                        UUID.fromString(row[0].toString()),
                        (String) row[1],
                        ((Number) row[2]).intValue(),
                        ((Number) row[3]).longValue(),
                        ((Number) row[4]).longValue(),
                        ((Number) row[5]).longValue()
                ))
                .toList();

        return new DashboardCompletoResponse(
                inicioEfetivo,
                fimEfetivo,
                kpis,
                porParteCorpo,
                porTempoCasa,
                porSetor
        );
    }
}