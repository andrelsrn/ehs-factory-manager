package com.fabrica.ehs.saude.servico;

import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.StatusColaborador;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.saude.dominio.*;
import com.fabrica.ehs.saude.dto.*;
import com.fabrica.ehs.saude.repositorio.AfastamentoRepositorio;
import com.fabrica.ehs.saude.repositorio.ConsultaMedicaRepositorio;
import com.fabrica.ehs.saude.repositorio.ProfissionalSaudeRepositorio;
import com.fabrica.ehs.seguranca.acidente.dominio.Acidente;
import com.fabrica.ehs.seguranca.acidente.repositorio.AcidenteRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaudeOcupacionalServico {

    private final ProfissionalSaudeRepositorio profissionalRepositorio;
    private final ConsultaMedicaRepositorio consultaRepositorio;
    private final AfastamentoRepositorio afastamentoRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;
    private final AcidenteRepositorio acidenteRepositorio;

    @Transactional
    public ProfissionalSaude cadastrarProfissional(CadastrarProfissionalRequest request) {
        if (profissionalRepositorio.existsByRegistroConselho(request.registroConselho())) {
            throw new RegraNegocioException("REGISTRO_DUPLICADO", "Já existe profissional cadastrado com este CRM/COREN.");
        }
        ProfissionalSaude profissional = ProfissionalSaude.builder()
                .nomeCompleto(request.nomeCompleto())
                .registroConselho(request.registroConselho())
                .especialidade(request.especialidade())
                .build();
        return profissionalRepositorio.save(profissional);
    }

    @Transactional(readOnly = true)
    public List<ProfissionalSaude> listarProfissionais() {
        return profissionalRepositorio.findByAtivoTrueOrderByNomeCompletoAsc();
    }

    @Transactional
    public ConsultaMedicaResponse agendarConsulta(AgendarConsultaRequest request) {
        Colaborador colaborador = colaboradorRepositorio.findById(request.colaboradorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        ProfissionalSaude medico = profissionalRepositorio.findById(request.medicoId())
                .orElseThrow(() -> new EntityNotFoundException("Profissional de saúde não encontrado."));

        if (!medico.getAtivo()) {
            throw new RegraNegocioException("MEDICO_INATIVO", "O profissional selecionado está inativo.");
        }

        if (consultaRepositorio.existsByMedicoIdAndAgendadaParaAndStatus(
                medico.getId(), request.agendadaPara(), StatusConsulta.SCHEDULED)) {
            throw new RegraNegocioException("HORARIO_OCUPADO", "O médico já possui consulta agendada neste horário.");
        }

        ConsultaMedica consulta = ConsultaMedica.builder()
                .colaborador(colaborador)
                .medico(medico)
                .tipoConsulta(request.tipoConsulta())
                .agendadaPara(request.agendadaPara())
                .build();

        return ConsultaMedicaResponse.de(consultaRepositorio.save(consulta));
    }

    @Transactional
    public ConsultaMedicaResponse concluirConsulta(UUID consultaId, ConcluirConsultaRequest request) {
        ConsultaMedica consulta = consultaRepositorio.findById(consultaId)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada."));

        consulta.setResultadoAso(request.resultadoAso());
        consulta.setStatus(StatusConsulta.COMPLETED);

        if (request.anotacoesClinicas() != null && !request.anotacoesClinicas().isBlank()) {
            // Ofuscação/encoding base para persistência em BYTEA (em produção, substituir por AES-256 via KMS)
            byte[] protegido = Base64.getEncoder().encode(request.anotacoesClinicas().getBytes(StandardCharsets.UTF_8));
            consulta.setProntuarioCriptografado(protegido);
        }

        return ConsultaMedicaResponse.de(consultaRepositorio.save(consulta));
    }

    @Transactional(readOnly = true)
    public List<ConsultaMedicaResponse> listarConsultas() {
        return consultaRepositorio.listarTodasDetalhado().stream()
                .map(ConsultaMedicaResponse::de)
                .toList();
    }

    @Transactional
    public AfastamentoResponse registrarAfastamento(RegistrarAfastamentoRequest request) {
        if (request.dataFim().isBefore(request.dataInicio())) {
            throw new RegraNegocioException("PERIODO_INVALIDO", "A data final do afastamento não pode ser anterior à data inicial.");
        }

        Colaborador colaborador = colaboradorRepositorio.findById(request.colaboradorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        Acidente acidente = null;
        if (request.acidenteId() != null) {
            acidente = acidenteRepositorio.findById(request.acidenteId())
                    .orElseThrow(() -> new EntityNotFoundException("Acidente vinculado não encontrado."));
        }

        int totalDias = (int) ChronoUnit.DAYS.between(request.dataInicio(), request.dataFim()) + 1;

        // Atualiza status do colaborador para AFASTADO (ON_LEAVE)
        colaborador.setStatus(StatusColaborador.ON_LEAVE);
        colaboradorRepositorio.save(colaborador);

        Afastamento afastamento = Afastamento.builder()
                .colaborador(colaborador)
                .acidente(acidente)
                .dataInicio(request.dataInicio())
                .dataFim(request.dataFim())
                .totalDias(totalDias)
                .codigoCid10(request.codigoCid10())
                .build();

        Afastamento salvo = afastamentoRepositorio.save(afastamento);
        return AfastamentoResponse.de(salvo, true);
    }

    @Transactional(readOnly = true)
    public List<AfastamentoResponse> listarAfastamentos(boolean visaoMedica) {
        return afastamentoRepositorio.listarTodosDetalhado().stream()
                .map(a -> AfastamentoResponse.de(a, visaoMedica))
                .toList();
    }
}