package com.fabrica.ehs.saude.servico;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dto.UsuarioAutenticado;
import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.dominio.StatusColaborador;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import com.fabrica.ehs.saude.dominio.*;
import com.fabrica.ehs.saude.dto.*;
import com.fabrica.ehs.saude.repositorio.*;
import com.fabrica.ehs.seguranca.acidente.dominio.Acidente;
import com.fabrica.ehs.seguranca.acidente.repositorio.AcidenteRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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
    private final ProntuarioMedicoRepositorio prontuarioRepositorio;
    private final EntradaProntuarioRepositorio entradaProntuarioRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;
    private final AcidenteRepositorio acidenteRepositorio;

    @Transactional
    public ProfissionalSaude cadastrarProfissional(CadastrarProfissionalRequest request) {
        if (profissionalRepositorio.existsByRegistroConselho(request.registroConselho())) {
            throw new RegraNegocioException("REGISTRO_DUPLICADO", "Já existe profissional cadastrado com este CRM/COREN/CRFa/CRP.");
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

        // Preenche a data de vencimento do ASO (padrão: 1 ano) se aprovado e não for consulta de especialidade
        if (consulta.getTipoConsulta() != TipoConsulta.SPECIALTY_CONSULT
                && request.resultadoAso() != ResultadoAso.UNFIT) {
            consulta.setDataVencimento(LocalDate.now().plusYears(1));
        }

        if (request.anotacoesClinicas() != null && !request.anotacoesClinicas().isBlank()) {
            byte[] protegido = Base64.getEncoder().encode(request.anotacoesClinicas().getBytes(StandardCharsets.UTF_8));
            consulta.setProntuarioCriptografado(protegido);
        }

        // Regra de admissão: gera matrícula somente se aprovado no ASO Admissional
        Colaborador colaborador = consulta.getColaborador();
        if (consulta.getTipoConsulta() == TipoConsulta.ASO_ADMISSION
                && colaborador.getStatus() == StatusColaborador.PRE_ADMISSION) {
            if (request.resultadoAso() == ResultadoAso.FIT
                    || request.resultadoAso() == ResultadoAso.FIT_WITH_RESTRICTIONS) {
                String novaMatricula = "MAT-" + LocalDate.now().getYear() + "-" + colaboradorRepositorio.proximoNumeroMatricula();
                colaborador.setMatricula(novaMatricula);
                colaborador.setStatus(StatusColaborador.ACTIVE);
            } else {
                colaborador.setStatus(StatusColaborador.UNFIT_ADMISSION);
            }
            colaboradorRepositorio.save(colaborador);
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
    public List<AfastamentoResponse> listarAfastamentos() {
        UsuarioAutenticado user = getUsuarioLogado();
        boolean visaoMedica = (user.papel() == PapelUsuario.SAUDE);

        return afastamentoRepositorio.listarTodosDetalhado().stream()
                .map(a -> AfastamentoResponse.de(a, visaoMedica))
                .toList();
    }

    @Transactional
    public ProntuarioCompletoResponse cadastrarCandidatoAso(CadastrarCandidatoAsoRequest request) {
        if (colaboradorRepositorio.existsByMatriculaOrCpf(null, request.cpf())) {
            throw new RegraNegocioException("CPF_DUPLICADO", "Já existe pessoa cadastrada com este CPF.");
        }

        SetorFabril setor = setorRepositorio.findById(request.setorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor fabril não encontrado."));

        Colaborador candidato = Colaborador.builder()
                .matricula(null)
                .nomeCompleto(request.nomeCompleto())
                .cpf(request.cpf())
                .dataAdmissao(request.dataAdmissaoPrevista() != null ? request.dataAdmissaoPrevista() : LocalDate.now())
                .cargo(request.cargo())
                .turno(request.turno())
                .setor(setor)
                .status(StatusColaborador.PRE_ADMISSION)
                .build();

        Colaborador salvo = colaboradorRepositorio.save(candidato);
        ProntuarioMedico prontuario = obterOuCriarProntuario(salvo);

        if (request.medicoId() != null && request.agendadaPara() != null) {
            agendarConsulta(new AgendarConsultaRequest(
                    salvo.getId(),
                    request.medicoId(),
                    TipoConsulta.ASO_ADMISSION,
                    request.agendadaPara()
            ));
        }

        return montarProntuarioResponse(salvo, prontuario, null, true);
    }

    @Transactional
    public ProntuarioCompletoResponse buscarProntuario(
            UUID colaboradorId,
            EspecialidadeMedica especialidade
    ) {
        Colaborador colaborador = colaboradorRepositorio.findById(colaboradorId)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador/candidato não encontrado."));

        UsuarioAutenticado user = getUsuarioLogado();
        boolean exibirSigilo = (user.papel() == PapelUsuario.SAUDE);

        ProntuarioMedico prontuario = obterOuCriarProntuario(colaborador);
        return montarProntuarioResponse(colaborador, prontuario, especialidade, exibirSigilo);
    }

    @Transactional
    public ProntuarioCompletoResponse atualizarCabecalhoProntuario(
            UUID colaboradorId,
            AtualizarCabecalhoProntuarioRequest request
    ) {
        Colaborador colaborador = colaboradorRepositorio.findById(colaboradorId)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador/candidato não encontrado."));

        ProntuarioMedico prontuario = obterOuCriarProntuario(colaborador);
        prontuario.setAlergias(request.alergias());
        prontuario.setTipoSanguineo(request.tipoSanguineo());
        prontuario.setContatoEmergencia(request.contatoEmergencia());
        prontuarioRepositorio.save(prontuario);

        return montarProntuarioResponse(colaborador, prontuario, null, true);
    }

    @Transactional
    public EntradaProntuarioResponse registrarEntradaProntuario(
            UUID colaboradorId,
            RegistrarEntradaProntuarioRequest request
    ) {
        Colaborador colaborador = colaboradorRepositorio.findById(colaboradorId)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador/candidato não encontrado."));

        ProntuarioMedico prontuario = obterOuCriarProntuario(colaborador);

        ProfissionalSaude profissional = profissionalRepositorio.findById(request.profissionalId())
                .orElseThrow(() -> new EntityNotFoundException("Profissional de saúde não encontrado."));

        ConsultaMedica consulta = null;
        if (request.consultaId() != null) {
            consulta = consultaRepositorio.findById(request.consultaId())
                    .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada."));
        }

        byte[] notasProtegidas = null;
        if (request.anotacoesConfidenciais() != null && !request.anotacoesConfidenciais().isBlank()) {
            notasProtegidas = Base64.getEncoder().encode(
                    request.anotacoesConfidenciais().getBytes(StandardCharsets.UTF_8)
            );
        }

        EntradaProntuario entrada = EntradaProntuario.builder()
                .prontuario(prontuario)
                .consulta(consulta)
                .profissional(profissional)
                .especialidade(request.especialidade())
                .tipoEntrada(request.tipoEntrada())
                .dadosEstruturados(request.dadosEstruturados())
                .resultadoTriagem(request.resultadoTriagem())
                .anotacoesConfidenciais(notasProtegidas)
                .build();

        return EntradaProntuarioResponse.de(entradaProntuarioRepositorio.save(entrada), true);
    }

    private ProntuarioMedico obterOuCriarProntuario(Colaborador colaborador) {
        return prontuarioRepositorio.findByColaboradorId(colaborador.getId())
                .orElseGet(() -> prontuarioRepositorio.save(
                        ProntuarioMedico.builder().colaborador(colaborador).build()
                ));
    }

    private ProntuarioCompletoResponse montarProntuarioResponse(
            Colaborador c,
            ProntuarioMedico p,
            EspecialidadeMedica especialidade,
            boolean exibirSigilo
    ) {
        List<EntradaProntuarioResponse> entradas = entradaProntuarioRepositorio
                .listarPorProntuario(p.getId(), especialidade).stream()
                .map(e -> EntradaProntuarioResponse.de(e, exibirSigilo))
                .toList();

        return new ProntuarioCompletoResponse(
                p.getId(),
                c.getId(),
                c.getNomeCompleto(),
                c.getMatricula(),
                c.getCargo(),
                c.getSetor().getNome(),
                c.getStatus(),
                p.getAlergias(),
                p.getTipoSanguineo(),
                p.getContatoEmergencia(),
                entradas
        );
    }

    private UsuarioAutenticado getUsuarioLogado() {
        return (UsuarioAutenticado) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }
}