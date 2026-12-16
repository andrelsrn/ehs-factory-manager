package com.fabrica.ehs.analytics.controlador;

import com.fabrica.ehs.analytics.dto.DashboardCompletoResponse;
import com.fabrica.ehs.analytics.servico.DashboardServico;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardControlador {

    private final DashboardServico dashboardServico;

    @GetMapping
    public DashboardCompletoResponse obterDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return dashboardServico.gerarDashboard(dataInicio, dataFim);
    }
}