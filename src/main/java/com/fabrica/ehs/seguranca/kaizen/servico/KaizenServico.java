package com.fabrica.ehs.seguranca.kaizen.servico;

import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import com.fabrica.ehs.seguranca.kaizen.dominio.KaizenSeguranca;
import com.fabrica.ehs.seguranca.kaizen.dto.AvaliarKaizenRequest;
import com.fabrica.ehs.seguranca.kaizen.dto.CadastrarKaizenRequest;
import com.fabrica.ehs.seguranca.kaizen.dto.KaizenResponse;
import com.fabrica.ehs.seguranca.kaizen.repositorio.KaizenSegurancaRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KaizenServico {

    private final KaizenSegurancaRepositorio kaizenRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;

    @Transactional
    public KaizenResponse cadastrar(CadastrarKaizenRequest request) {
        Colaborador autor = colaboradorRepositorio.findById(request.autorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador autor não encontrado."));

        SetorFabril setor = setorRepositorio.findById(request.setorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor fabril não encontrado."));

        KaizenSeguranca kaizen = KaizenSeguranca.builder()
                .titulo(request.titulo())
                .autor(autor)
                .setor(setor)
                .categoria(request.categoria())
                .pontuacaoErgonomicaAntes(request.pontuacaoErgonomicaAntes())
                .urlImagemAntes(request.urlImagemAntes())
                .descricaoProblema(request.descricaoProblema())
                .solucaoImplementada(request.solucaoImplementada())
                .build();

        return KaizenResponse.de(kaizenRepositorio.save(kaizen));
    }

    @Transactional
    public KaizenResponse avaliar(UUID id, AvaliarKaizenRequest request) {
        KaizenSeguranca kaizen = kaizenRepositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kaizen não encontrado."));

        kaizen.setStatus(request.status());
        if (request.pontuacaoErgonomicaDepois() != null) {
            kaizen.setPontuacaoErgonomicaDepois(request.pontuacaoErgonomicaDepois());
        }
        if (request.urlImagemDepois() != null) {
            kaizen.setUrlImagemDepois(request.urlImagemDepois());
        }

        return KaizenResponse.de(kaizenRepositorio.save(kaizen));
    }

    @Transactional(readOnly = true)
    public List<KaizenResponse> listarTodos() {
        return kaizenRepositorio.listarTodosDetalhado().stream()
                .map(KaizenResponse::de)
                .toList();
    }
}