package com.fabrica.ehs.seguranca.kaizen.controlador;

import com.fabrica.ehs.seguranca.kaizen.dto.AvaliarKaizenRequest;
import com.fabrica.ehs.seguranca.kaizen.dto.CadastrarKaizenRequest;
import com.fabrica.ehs.seguranca.kaizen.dto.KaizenResponse;
import com.fabrica.ehs.seguranca.kaizen.servico.KaizenServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/kaizens")
@RequiredArgsConstructor
public class KaizenControlador {

    private final KaizenServico kaizenServico;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KaizenResponse cadastrar(@RequestBody @Valid CadastrarKaizenRequest request) {
        return kaizenServico.cadastrar(request);
    }

    @PatchMapping("/{id}/avaliar")
    public KaizenResponse avaliar(@PathVariable UUID id, @RequestBody @Valid AvaliarKaizenRequest request) {
        return kaizenServico.avaliar(id, request);
    }

    @GetMapping
    public List<KaizenResponse> listar() {
        return kaizenServico.listarTodos();
    }
}