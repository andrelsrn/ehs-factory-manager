package com.fabrica.ehs.seguranca.treinamento.servico;

import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.seguranca.treinamento.dominio.*;
import com.fabrica.ehs.seguranca.treinamento.dto.*;
import com.fabrica.ehs.seguranca.treinamento.repositorio.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TreinamentoServico {

    private final CatalogoTreinamentoRepositorio catalogoRepositorio;
    private final TreinamentoColaboradorRepositorio treinamentoRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;

    @Transactional
    public CatalogoTreinamento cadastrarCatalogo(CadastrarCatalogoTreinamentoRequest req) {
        CatalogoTreinamento item = CatalogoTreinamento.builder()
                .nome(req.nome())
                .codigoNr(req.codigoNr().toUpperCase())
                .validadeMeses(req.validadeMeses())
                .cargaHorariaHoras(req.cargaHorariaHoras())
                .ativo(true)
                .build();
        return catalogoRepositorio.save(item);
    }

    @Transactional(readOnly = true)
    public List<CatalogoTreinamento> listarCatalogo() {
        return catalogoRepositorio.findByAtivoTrueOrderByCodigoNrAsc();
    }

    @Transactional
    public ItemCarteirinhaResponse registrarTreinamento(RegistrarTreinamentoRequest req) {
        Colaborador colaborador = colaboradorRepositorio.findById(req.colaboradorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        CatalogoTreinamento catalogo = catalogoRepositorio.findById(req.treinamentoId())
                .orElseThrow(() -> new EntityNotFoundException("Treinamento não encontrado no catálogo."));

        LocalDate vencimento = req.dataRealizacao().plusMonths(catalogo.getValidadeMeses());
        StatusTreinamento status = calcularStatus(vencimento);

        TreinamentoColaborador salvo = treinamentoRepositorio.save(
                TreinamentoColaborador.builder()
                        .colaborador(colaborador)
                        .treinamento(catalogo)
                        .dataRealizacao(req.dataRealizacao())
                        .dataVencimento(vencimento)
                        .nomeInstrutor(req.nomeInstrutor())
                        .urlCertificado(req.urlCertificado())
                        .status(status)
                        .build()
        );

        return new ItemCarteirinhaResponse(
                salvo.getId(), catalogo.getCodigoNr(), catalogo.getNome(),
                catalogo.getCargaHorariaHoras(), salvo.getDataRealizacao(),
                salvo.getDataVencimento(), salvo.getNomeInstrutor(),
                salvo.getUrlCertificado(), status
        );
    }

    @Transactional(readOnly = true)
    public CarteirinhaDigitalResponse obterCarteirinha(UUID colaboradorId) {
        Colaborador c = colaboradorRepositorio.findById(colaboradorId)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        List<ItemCarteirinhaResponse> itens = treinamentoRepositorio.listarPorColaborador(colaboradorId)
                .stream()
                .map(t -> new ItemCarteirinhaResponse(
                        t.getId(),
                        t.getTreinamento().getCodigoNr(),
                        t.getTreinamento().getNome(),
                        t.getTreinamento().getCargaHorariaHoras(),
                        t.getDataRealizacao(),
                        t.getDataVencimento(),
                        t.getNomeInstrutor(),
                        t.getUrlCertificado(),
                        calcularStatus(t.getDataVencimento())
                ))
                .toList();

        return new CarteirinhaDigitalResponse(
                c.getId(), c.getNomeCompleto(), c.getMatricula(),
                c.getCargo(), c.getSetor().getNome(), itens
        );
    }

    private StatusTreinamento calcularStatus(LocalDate vencimento) {
        LocalDate hoje = LocalDate.now();
        if (vencimento.isBefore(hoje)) return StatusTreinamento.EXPIRED;
        if (!vencimento.isAfter(hoje.plusDays(30))) return StatusTreinamento.EXPIRING;
        return StatusTreinamento.VALID;
    }
}