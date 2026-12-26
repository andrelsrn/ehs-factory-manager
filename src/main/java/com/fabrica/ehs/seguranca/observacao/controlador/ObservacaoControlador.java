package com.fabrica.ehs.seguranca.observacao.controlador;

import com.fabrica.ehs.seguranca.observacao.dto.*;
import com.fabrica.ehs.seguranca.observacao.servico.ObservacaoServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ObservacaoControlador {

    private final ObservacaoServico observacaoServico;

    @PostMapping("/observacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservacaoResponse registrar(@RequestBody @Valid RegistrarObservacaoRequest request) {
        return observacaoServico.registrar(request);
    }

    @GetMapping("/observacoes")
    public List<ObservacaoResponse> listar() {
        return observacaoServico.listarTodas();
    }

    @PatchMapping("/observacoes/{id}/tratar")
    public ObservacaoResponse tratar(@PathVariable UUID id, @RequestBody @Valid TratarObservacaoRequest request) {
        return observacaoServico.tratar(id, request);
    }

    @GetMapping("/dashboard/piramide-bird")
    public PiramideBirdResponse obterPiramideBird(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return observacaoServico.obterPiramideBird(dataInicio, dataFim);
    }
}