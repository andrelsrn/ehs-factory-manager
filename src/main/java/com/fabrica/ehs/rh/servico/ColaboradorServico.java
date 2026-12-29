package com.fabrica.ehs.rh.servico;

import com.fabrica.ehs.auth.dominio.PapelUsuario;
import com.fabrica.ehs.auth.dto.UsuarioAutenticado;
import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.dto.AtualizarColaboradorRequest;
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
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ColaboradorServico {

    private final ColaboradorRepositorio colaboradorRepositorio;
    private final SetorFabrilRepositorio setorRepositorio;

    private UsuarioAutenticado getUsuarioLogado() {
        return (UsuarioAutenticado) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorResponse> listarTodos(Pageable pageable) {
        UsuarioAutenticado user = getUsuarioLogado();
        if (user.papel() == PapelUsuario.SUPERVISOR) {
            if (user.setorId() == null) {
                return Page.empty(pageable);
            }
            return colaboradorRepositorio.findBySetorId(user.setorId(), pageable)
                    .map(ColaboradorResponse::de);
        }
        return colaboradorRepositorio.findAll(pageable).map(ColaboradorResponse::de);
    }

    @Transactional(readOnly = true)
    public ColaboradorResponse buscarPorId(UUID id) {
        return colaboradorRepositorio.findById(id)
                .map(ColaboradorResponse::de)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));
    }

    @Transactional
    public ColaboradorResponse cadastrar(CadastrarColaboradorRequest request) {
        String matriculaFinal = (request.matricula() != null && !request.matricula().isBlank())
                ? request.matricula().trim()
                : "MAT-" + LocalDate.now().getYear() + "-" + colaboradorRepositorio.proximoNumeroMatricula();

        if (colaboradorRepositorio.existsByMatriculaOrCpf(matriculaFinal, request.cpf())) {
            throw new RegraNegocioException("COLABORADOR_DUPLICADO", "Já existe colaborador cadastrado com esta matrícula ou CPF.");
        }

        SetorFabril setor = setorRepositorio.findById(request.setorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor fabril não encontrado."));

        Colaborador colaborador = Colaborador.builder()
                .matricula(matriculaFinal)
                .nomeCompleto(request.nomeCompleto())
                .cpf(request.cpf())
                .dataAdmissao(request.dataAdmissao())
                .cargo(request.cargo())
                .turno(request.turno())
                .setor(setor)
                .build();

        return ColaboradorResponse.de(colaboradorRepositorio.save(colaborador));
    }

    @Transactional
    public ColaboradorResponse atualizar(UUID id, AtualizarColaboradorRequest request) {
        Colaborador colaborador = colaboradorRepositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        SetorFabril setor = setorRepositorio.findById(request.setorId())
                .orElseThrow(() -> new EntityNotFoundException("Setor fabril não encontrado."));

        colaborador.setNomeCompleto(request.nomeCompleto());
        colaborador.setDataAdmissao(request.dataAdmissao());
        colaborador.setCargo(request.cargo());
        colaborador.setTurno(request.turno());
        colaborador.setSetor(setor);
        colaborador.setStatus(request.status());

        return ColaboradorResponse.de(colaboradorRepositorio.save(colaborador));
    }
}