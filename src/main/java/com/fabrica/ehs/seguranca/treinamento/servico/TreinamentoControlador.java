package com.fabrica.ehs.seguranca.treinamento.controlador;

import com.fabrica.ehs.seguranca.treinamento.dominio.CatalogoTreinamento;
import com.fabrica.ehs.seguranca.treinamento.dto.*;
import com.fabrica.ehs.seguranca.treinamento.servico.TreinamentoServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treinamentos")
@RequiredArgsConstructor
public class TreinamentoControlador {

    private final TreinamentoServico servico;

    @PostMapping("/catalogo")
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogoTreinamento cadastrarCatalogo(@RequestBody @Valid CadastrarCatalogoTreinamentoRequest req) {
        return servico.cadastrarCatalogo(req);
    }

    @GetMapping("/catalogo")
    public List<CatalogoTreinamento> listarCatalogo() {
        return servico.listarCatalogo();
    }

    @PostMapping("/realizados")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemCarteirinhaResponse registrarTreinamento(@RequestBody @Valid RegistrarTreinamentoRequest req) {
        return servico.registrarTreinamento(req);
    }

    @GetMapping("/carteirinha/{colaboradorId}")
    public CarteirinhaDigitalResponse obterCarteirinha(@PathVariable UUID colaboradorId) {
        return servico.obterCarteirinha(colaboradorId);
    }
}