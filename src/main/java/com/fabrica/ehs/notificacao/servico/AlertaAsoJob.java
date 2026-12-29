package com.fabrica.ehs.notificacao.servico;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dominio.Usuario;
import com.fabrica.ehs.auth.repositorio.UsuarioRepositorio;
import com.fabrica.ehs.notificacao.dominio.LogNotificacao;
import com.fabrica.ehs.notificacao.repositorio.LogNotificacaoRepositorio;
import com.fabrica.ehs.saude.dominio.ConsultaMedica;
import com.fabrica.ehs.saude.repositorio.ConsultaMedicaRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertaAsoJob {

    private final ConsultaMedicaRepositorio consultaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final LogNotificacaoRepositorio logRepositorio;

    // Roda todo dia às 07:00 da manhã (horário de Brasília)
    @Scheduled(cron = "0 0 7 * * *", zone = "America/Sao_Paulo")
    public void verificarAsosPendentes() {
        LocalDate hoje = LocalDate.now();
        List<ConsultaMedica> pendentes = consultaRepositorio.buscarAsosVencidosOuAVencer(hoje.plusDays(30));

        if (pendentes.isEmpty()) {
            log.info("[ALERTA ASO] Nenhum ASO vencido ou a vencer nos próximos 30 dias.");
            return;
        }

        // Agrupa as consultas por Setor
        Map<UUID, List<ConsultaMedica>> porSetor = pendentes.stream()
                .collect(Collectors.groupingBy(c -> c.getColaborador().getSetor().getId()));

        List<Usuario> supervisores = usuarioRepositorio.findAll().stream()
                .filter(u -> Boolean.TRUE.equals(u.getAtivo())
                        && u.getPapel() == PapelUsuario.SUPERVISOR
                        && u.getSetor() != null)
                .toList();

        for (Usuario supervisor : supervisores) {
            List<ConsultaMedica> doSetor = porSetor.getOrDefault(supervisor.getSetor().getId(), List.of());
            if (doSetor.isEmpty()) continue;

            List<String> linhasEmail = new ArrayList<>();
            List<LogNotificacao> novosLogs = new ArrayList<>();

            for (ConsultaMedica c : doSetor) {
                long dias = ChronoUnit.DAYS.between(hoje, c.getDataVencimento());
                String estagio = calcularEstagio(dias);
                if (estagio == null) continue;

                boolean jaEnviado = logRepositorio
                        .existsByTipoReferenciaAndReferenciaIdAndEstagioAlertaAndEmailDestinatario(
                                "ASO_EXPIRATION", c.getId(), estagio, supervisor.getEmail()
                        );
                if (jaEnviado) continue;

                String situacao = dias < 0
                        ? "VENCIDO há " + Math.abs(dias) + " dia(s)"
                        : "Vence em " + dias + " dia(s)";

                linhasEmail.add(String.format(
                        "- %s (%s) | Vencimento: %s | %s",
                        c.getColaborador().getNomeCompleto(),
                        c.getColaborador().getMatricula(),
                        c.getDataVencimento(),
                        situacao
                ));

                novosLogs.add(LogNotificacao.builder()
                        .tipoReferencia("ASO_EXPIRATION")
                        .referenciaId(c.getId())
                        .emailDestinatario(supervisor.getEmail())
                        .estagioAlerta(estagio)
                        .build());
            }

            if (!linhasEmail.isEmpty()) {
                String assunto = "[Orbis] Alerta de ASOs - Setor " + supervisor.getSetor().getNome();
                String corpo = "Olá, " + supervisor.getNomeCompleto() + ".\n\n"
                        + "Os seguintes colaboradores estão com o ASO vencido ou próximo do vencimento:\n\n"
                        + String.join("\n", linhasEmail)
                        + "\n\nAcesse o Orbis para acompanhar o agendamento junto à Saúde Ocupacional.";

                enviarEmail(supervisor.getEmail(), assunto, corpo);
                logRepositorio.saveAll(novosLogs);
            }
        }
    }

    private String calcularEstagio(long dias) {
        if (dias < 0) return "EXPIRED";
        if (dias <= 7) return "DAYS_7";
        if (dias <= 15) return "DAYS_15";
        if (dias <= 30) return "DAYS_30";
        return null;
    }

    private void enviarEmail(String para, String assunto, String corpo) {
        // TODO: substituir pelo disparo real via Resend API ou JavaMailSender
        log.info("[EMAIL SIMULADO] Para: {} | Assunto: {}\n{}", para, assunto, corpo);
    }
}