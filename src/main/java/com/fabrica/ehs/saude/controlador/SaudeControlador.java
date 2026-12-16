package com.fabrica.ehs.saude.controlador;

import com.fabrica.ehs.saude.dominio.ProfissionalSaude;
import com.fabrica.ehs.saude.dto.*;
import com.fabrica.ehs.saude.servico.SaudeOcupacionalServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/saude")
@RequiredArgsConstructor
public class SaudeControlador {

    private final SaudeOcupacionalServico saudeServico;

    @PostMapping("/equipe-medica")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfissionalSaude cadastrarProfissional(@RequestBody @Valid CadastrarProfissionalRequest request) {
        return saudeServico.cadastrarProfissional(request);
    }

    @GetMapping("/equipe-medica")
    public List<ProfissionalSaude> listarProfissionais() {
        return saudeServico.listarProfissionais();
    }

    @PostMapping("/consultas")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultaMedicaResponse agendarConsulta(@RequestBody @Valid AgendarConsultaRequest request) {
        return saudeServico.agendarConsulta(request);
    }

    @PatchMapping("/consultas/{id}/concluir")
    public ConsultaMedicaResponse concluirConsulta(
            @PathVariable UUID id,
            @RequestBody @Valid ConcluirConsultaRequest request) {
        return saudeServico.concluirConsulta(id, request);
    }

    @GetMapping("/consultas")
    public List<ConsultaMedicaResponse> listarConsultas() {
        return saudeServico.listarConsultas();
    }

    @PostMapping("/afastamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public AfastamentoResponse registrarAfastamento(@RequestBody @Valid RegistrarAfastamentoRequest request) {
        return saudeServico.registrarAfastamento(request);
    }

    @GetMapping("/afastamentos")
    public List<AfastamentoResponse> listarAfastamentos(@RequestParam(defaultValue = "false") boolean visaoMedica) {
        return saudeServico.listarAfastamentos(visaoMedica);
    }
}