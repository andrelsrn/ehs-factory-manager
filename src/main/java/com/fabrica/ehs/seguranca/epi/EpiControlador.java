package com.fabrica.ehs.seguranca.epi.controlador;

import com.fabrica.ehs.seguranca.epi.dominio.Epi;
import com.fabrica.ehs.seguranca.epi.dto.CadastrarEpiRequest;
import com.fabrica.ehs.seguranca.epi.dto.EntregaEpiResponse;
import com.fabrica.ehs.seguranca.epi.dto.RegistrarEntregaEpiRequest;
import com.fabrica.ehs.seguranca.epi.servico.EpiServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EpiControlador {

    private final EpiServico epiServico;

    @PostMapping("/epis")
    @ResponseStatus(HttpStatus.CREATED)
    public Epi cadastrarEpi(@RequestBody @Valid CadastrarEpiRequest request) {
        return epiServico.cadastrarEpi(request);
    }

    @GetMapping("/epis")
    public List<Epi> listarEpis() {
        return epiServico.listarCatalogo();
    }

    @PostMapping("/entregas-epi")
    @ResponseStatus(HttpStatus.CREATED)
    public EntregaEpiResponse registrarEntrega(@RequestBody @Valid RegistrarEntregaEpiRequest request) {
        return epiServico.registrarEntrega(request);
    }

    @GetMapping("/entregas-epi/vencendo")
    public List<EntregaEpiResponse> listarVencendo(@RequestParam(defaultValue = "15") int dias) {
        return epiServico.listarVencendoNosProximosDias(dias);
    }
}