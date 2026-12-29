package com.fabrica.ehs.analytics.servico;

import com.fabrica.ehs.analytics.dto.*;
import com.fabrica.ehs.analytics.repositorio.DashboardRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardServico {

    private static final String[] DIAS_SEMANA = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"};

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

        // Verifica se o usuário autenticado é do papel SAUDE (LGPD)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean ehSaude = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SAUDE"));

        // Resumo operacional (dias sem acidentes, atendimentos hoje, razão QA/ACD, redução REBA)
        Object[] resumoRaw = dashboardRepositorio.buscarResumoOperacional(inicioDateTime, fimDateTime);
        LocalDateTime ultimoAcidenteComAfast = toLocalDateTime(resumoRaw[0]);
        Long diasSemAcidente = ultimoAcidenteComAfast != null
                ? Math.max(0L, ChronoUnit.DAYS.between(ultimoAcidenteComAfast.toLocalDate(), LocalDate.now()))
                : null;
        Long atendimentosHoje = ehSaude ? ((Number) resumoRaw[1]).longValue() : null;
        long reducaoErgonomica = ((Number) resumoRaw[2]).longValue();
        double razaoQaAcd = totalAcidentes > 0
                ? Math.round((kpis.totalQuaseAcidentes() * 100.0) / totalAcidentes) / 100.0
                : kpis.totalQuaseAcidentes();

        ResumoOperacionalSstResponse resumoOperacional = new ResumoOperacionalSstResponse(
                diasSemAcidente,
                ultimoAcidenteComAfast,
                atendimentosHoje,
                razaoQaAcd,
                reducaoErgonomica
        );

        // Comparativo com período anterior de mesma duração
        long duracaoDias = Math.max(1L, ChronoUnit.DAYS.between(inicioEfetivo, fimEfetivo) + 1);
        LocalDate fimAnterior = inicioEfetivo.minusDays(1);
        LocalDate inicioAnterior = fimAnterior.minusDays(duracaoDias - 1);

        Object[] anteriorRaw = dashboardRepositorio.buscarTotaisPeriodoAnterior(
                inicioAnterior.atStartOfDay(),
                fimAnterior.atTime(LocalTime.MAX),
                inicioAnterior,
                fimAnterior
        );
        long acidentesAnt = ((Number) anteriorRaw[0]).longValue();
        long diasPerdidosAnt = ((Number) anteriorRaw[1]).longValue();

        ComparativoPeriodoResponse comparativo = new ComparativoPeriodoResponse(
                acidentesAnt,
                totalAcidentes - acidentesAnt,
                diasPerdidosAnt,
                kpis.totalDiasPerdidosAfastamento() - diasPerdidosAnt
        );

        List<AcidentePorParteCorpoResponse> porParteCorpo = dashboardRepositorio
                .buscarAcidentesPorParteCorpo(inicioDateTime, fimDateTime).stream()
                .map(row -> {
                    long qtd = ((Number) row[2]).longValue();
                    double pct = totalAcidentes > 0 ? Math.round((qtd * 1000.0) / totalAcidentes) / 10.0 : 0.0;
                    return new AcidentePorParteCorpoResponse((String) row[0], (String) row[1], qtd, pct);
                })
                .toList();

        List<AcidentePorTempoCasaResponse> porTempoCasa = dashboardRepositorio
                .buscarAcidentesPorTempoCasa(inicioDateTime, fimDateTime).stream()
                .map(row -> {
                    long qtd = ((Number) row[1]).longValue();
                    double pct = totalAcidentes > 0 ? Math.round((qtd * 1000.0) / totalAcidentes) / 10.0 : 0.0;
                    return new AcidentePorTempoCasaResponse((String) row[0], qtd, pct);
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

        List<TendenciaMensalResponse> tendenciaMensal = dashboardRepositorio
                .buscarTendenciaMensal(inicioEfetivo, fimEfetivo).stream()
                .map(row -> new TendenciaMensalResponse(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        ((Number) row[2]).longValue(),
                        ((Number) row[3]).longValue()
                ))
                .toList();

        List<AcidentePorDiaSemanaResponse> porDiaSemana = dashboardRepositorio
                .buscarAcidentesPorDiaSemana(inicioDateTime, fimDateTime).stream()
                .map(row -> {
                    int num = ((Number) row[0]).intValue();
                    String nome = (num >= 0 && num < DIAS_SEMANA.length) ? DIAS_SEMANA[num] : "?";
                    return new AcidentePorDiaSemanaResponse(num, nome, ((Number) row[1]).longValue());
                })
                .toList();

        List<AcidentePorTurnoResponse> porTurno = dashboardRepositorio
                .buscarAcidentesPorTurno(inicioDateTime, fimDateTime).stream()
                .map(row -> new AcidentePorTurnoResponse((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new DashboardCompletoResponse(
                inicioEfetivo,
                fimEfetivo,
                kpis,
                resumoOperacional,
                comparativo,
                porParteCorpo,
                porTempoCasa,
                porSetor,
                tendenciaMensal,
                porDiaSemana,
                porTurno
        );
    }

    private LocalDateTime toLocalDateTime(Object valor) {
        if (valor == null) return null;
        if (valor instanceof LocalDateTime ldt) return ldt;
        if (valor instanceof Timestamp ts) return ts.toLocalDateTime();
        throw new IllegalStateException("Tipo de data inesperado: " + valor.getClass());
    }
}