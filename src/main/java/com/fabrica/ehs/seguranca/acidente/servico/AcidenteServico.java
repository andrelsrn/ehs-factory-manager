package com.fabrica.ehs.seguranca.acidente.servico;

import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import com.fabrica.ehs.seguranca.acidente.dominio.*;
import com.fabrica.ehs.seguranca.acidente.dto.AcidenteResponse;
import com.fabrica.ehs.seguranca.acidente.dto.AtualizarAnaliseHolisticaRequest;
import com.fabrica.ehs.seguranca.acidente.dto.RegistrarAcidenteRequest;
import com.fabrica.ehs.seguranca.acidente.repositorio.AcidenteRepositorio;
import com.fabrica.ehs.seguranca.acidente.repositorio.ParteCorpoRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AcidenteServico {

    private final AcidenteRepositorio acidenteRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;
    private final ParteCorpoRepositorio parteCorpoRepositorio;

    @Transactional
    public AcidenteResponse registrar(RegistrarAcidenteRequest request) {
        Colaborador colaborador = colaboradorRepositorio.findById(request.colaboradorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        if (request.dataHoraOcorrencia().toLocalDate().isBefore(colaborador.getDataAdmissao())) {
            throw new RegraNegocioException("DATA_ACIDENTE_INVALIDA",
                    "A data do acidente não pode ser anterior à data de admissão do colaborador (" + colaborador.getDataAdmissao() + ").");
        }

        SetorFabril setorOcorrencia = setorRepositorio.findById(request.setorOcorrenciaId())
                .orElseThrow(() -> new EntityNotFoundException("Setor de ocorrência não encontrado."));

        ParteCorpo parteCorpo = null;
        if (request.parteCorpoId() != null) {
            parteCorpo = parteCorpoRepositorio.findById(request.parteCorpoId())
                    .orElseThrow(() -> new EntityNotFoundException("Parte do corpo não encontrada."));
        }

        // Calcula automaticamente quantos dias de casa o colaborador tinha no momento do acidente
        int diasDeCasa = colaborador.calcularDiasDeCasaEm(request.dataHoraOcorrencia().toLocalDate());

        String protocolo = "ACD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        Acidente acidente = Acidente.builder()
                .numeroProtocolo(protocolo)
                .colaborador(colaborador)
                .setorOcorrencia(setorOcorrencia)
                .dataHoraOcorrencia(request.dataHoraOcorrencia())
                .diasCasaNoAcidente(diasDeCasa)
                .tipoAcidente(request.tipoAcidente())
                .gravidade(request.gravidade())
                .parteCorpo(parteCorpo)
                .numeroCat(request.numeroCat())
                .descricao(request.descricao())
                .build();

        return AcidenteResponse.de(acidenteRepositorio.save(acidente));
    }

    @Transactional
    public AcidenteResponse registrarAnaliseHolistica(UUID acidenteId, AtualizarAnaliseHolisticaRequest request) {
        Acidente acidente = acidenteRepositorio.findById(acidenteId)
                .orElseThrow(() -> new EntityNotFoundException("Acidente não encontrado."));

        AnaliseHolistica analise = new AnaliseHolistica(
                request.categoriaCausaRaiz(),
                request.cincoPorques(),
                request.ishikawa(),
                request.resumoAcoesCorretivas()
        );

        acidente.setAnaliseHolistica(analise);
        if (request.novoStatus() != null) {
            acidente.setStatus(request.novoStatus());
        } else {
            acidente.setStatus(StatusAcidente.ACTION_PLAN_OPEN);
        }

        return AcidenteResponse.de(acidenteRepositorio.save(acidente));
    }

    @Transactional(readOnly = true)
    public List<AcidenteResponse> listarTodos() {
        return acidenteRepositorio.listarTodosDetalhado().stream()
                .map(AcidenteResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ParteCorpo> listarPartesCorpo() {
        return parteCorpoRepositorio.findAllByOrderByGrupoAnatomicoAscNomeAsc();
    }
}