package com.fabrica.ehs.seguranca.observacao.servico;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dto.UsuarioAutenticado;
import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import com.fabrica.ehs.seguranca.observacao.dominio.ObservacaoSeguranca;
import com.fabrica.ehs.seguranca.observacao.dominio.StatusObservacao;
import com.fabrica.ehs.seguranca.observacao.dto.*;
import com.fabrica.ehs.seguranca.observacao.repositorio.ObservacaoRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ObservacaoServico {

    private final ObservacaoRepositorio observacaoRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;

    @Transactional
    public ObservacaoResponse registrar(RegistrarObservacaoRequest request) {
        SetorFabril setorTrabalho = setorRepositorio.findById(request.setorTrabalhoId())
                .orElseThrow(() -> new EntityNotFoundException("Setor de trabalho não encontrado."));

        SetorFabril setorOcorrencia = setorRepositorio.findById(request.setorOcorrenciaId())
                .orElseThrow(() -> new EntityNotFoundException("Setor da ocorrência não encontrado."));

        String protocolo = "OBS-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        ObservacaoSeguranca obs = ObservacaoSeguranca.builder()
                .numeroProtocolo(protocolo)
                .nomeReportante(request.nomeReportante())
                .matriculaReportante(request.matriculaReportante())
                .setorTrabalho(setorTrabalho)
                .setorOcorrencia(setorOcorrencia)
                .tipoObservacao(request.tipoObservacao())
                .itemSelecionado(request.itemSelecionado())
                .detalhes(request.detalhes())
                .build();

        return ObservacaoResponse.de(observacaoRepositorio.save(obs));
    }

    @Transactional(readOnly = true)
    public List<ObservacaoResponse> listarTodas() {
        UsuarioAutenticado user = getUsuarioLogado();

        return observacaoRepositorio.listarTodasDetalhado().stream()
                .filter(o -> user.papel() != PapelUsuario.SUPERVISOR
                        || o.getSetorOcorrencia().getId().equals(user.setorId()))
                .map(ObservacaoResponse::de)
                .toList();
    }

    @Transactional
    public ObservacaoResponse tratar(UUID id, TratarObservacaoRequest request) {
        ObservacaoSeguranca obs = observacaoRepositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Observação não encontrada."));

        UsuarioAutenticado user = getUsuarioLogado();
        if (user.papel() == PapelUsuario.SUPERVISOR
                && !obs.getSetorOcorrencia().getId().equals(user.setorId())) {
            throw new RegraNegocioException("ACESSO_NEGADO_SETOR",
                    "Você só pode tratar observações do seu próprio setor.");
        }

        obs.setStatus(request.status());
        if (request.acaoTomada() != null) {
            obs.setAcaoTomada(request.acaoTomada());
        }
        if (request.status() == StatusObservacao.RESOLVED) {
            obs.setResolvidoEm(LocalDateTime.now());
        }

        return ObservacaoResponse.de(observacaoRepositorio.save(obs));
    }

    @Transactional(readOnly = true)
    public PiramideBirdResponse obterPiramideBird(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate inicioEfetivo = dataInicio != null ? dataInicio : LocalDate.now().withDayOfYear(1);
        LocalDate fimEfetivo = dataFim != null ? dataFim : LocalDate.now();

        List<Object[]> resultado = observacaoRepositorio.buscarDadosPiramideBird(
                inicioEfetivo.atStartOfDay(),
                fimEfetivo.atTime(LocalTime.MAX)
        );

        Object[] row = resultado.get(0);

        long graves = ((Number) row[0]).longValue();
        long semAfastamento = ((Number) row[1]).longValue();
        long quaseAcidentes = ((Number) row[2]).longValue();
        long condicoes = ((Number) row[3]).longValue();
        long comportamentos = ((Number) row[4]).longValue();

        return new PiramideBirdResponse(
                graves,
                semAfastamento,
                quaseAcidentes,
                condicoes,
                comportamentos,
                condicoes + comportamentos
        );
    }

    private UsuarioAutenticado getUsuarioLogado() {
        return (UsuarioAutenticado) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }
}