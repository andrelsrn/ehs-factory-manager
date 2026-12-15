package com.fabrica.ehs.rh.servico;

import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.dto.CadastrarColaboradorRequest;
import com.fabrica.ehs.rh.dto.ColaboradorResponse;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ColaboradorServico {

    private final ColaboradorRepositorio colaboradorRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;

    @Transactional
    public ColaboradorResponse cadastrar(CadastrarColaboradorRequest request) {
        if (colaboradorRepositorio.existsByMatriculaOrCpf(request.matricula(), request.cpf())) {
            throw new RegraNegocioException("COLABORADOR_DUPLICADO", "Já existe colaborador cadastrado com esta matrícula ou CPF.");
        }

        SetorFabril setor = setorRepositorio.findById(request.setorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor fabril não encontrado."));

        Colaborador colaborador = Colaborador.builder()
                .matricula(request.matricula())
                .nomeCompleto(request.nomeCompleto())
                .cpf(request.cpf())
                .dataAdmissao(request.dataAdmissao())
                .cargo(request.cargo())
                .turno(request.turno())
                .setor(setor)
                .build();

        return ColaboradorResponse.de(colaboradorRepositorio.save(colaborador));
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorResponse> listarTodos(Pageable pageable) {
        return colaboradorRepositorio.findAll(pageable).map(ColaboradorResponse::de);
    }

    @Transactional(readOnly = true)
    public ColaboradorResponse buscarPorId(UUID id) {
        return colaboradorRepositorio.findById(id)
                .map(ColaboradorResponse::de)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));
    }
}