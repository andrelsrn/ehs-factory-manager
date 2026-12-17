package com.fabrica.ehs.rh.controlador;

import com.fabrica.ehs.rh.dominio.SetorFabril;
import com.fabrica.ehs.rh.dto.AtualizarColaboradorRequest;
import com.fabrica.ehs.rh.dto.CadastrarColaboradorRequest;
import com.fabrica.ehs.rh.dto.ColaboradorResponse;
import com.fabrica.ehs.rh.repositorio.SetorFabrilRepositorio;
import com.fabrica.ehs.rh.servico.ColaboradorServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RhControlador {

    private final ColaboradorServico colaboradorServico;
    private final SetorFabrilRepositorio setorRepositorio;

    @GetMapping("/setores")
    public List<SetorFabril> listarSetores() {
        return setorRepositorio.findByAtivoTrueOrderByNomeAsc();
    }

    @PostMapping("/colaboradores")
    @ResponseStatus(HttpStatus.CREATED)
    public ColaboradorResponse cadastrarColaborador(@RequestBody @Valid CadastrarColaboradorRequest request) {
        return colaboradorServico.cadastrar(request);
    }

    @GetMapping("/colaboradores")
    public Page<ColaboradorResponse> listarColaboradores(Pageable pageable) {
        return colaboradorServico.listarTodos(pageable);
    }

    @GetMapping("/colaboradores/{id}")
    public ColaboradorResponse buscarColaborador(@PathVariable UUID id) {
        return colaboradorServico.buscarPorId(id);
    }

    @PutMapping("/colaboradores/{id}")
    public ColaboradorResponse atualizarColaborador(
            @PathVariable UUID id,
            @RequestBody @Valid AtualizarColaboradorRequest request) {
        return colaboradorServico.atualizar(id, request);
    }
}