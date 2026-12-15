package com.fabrica.ehs.seguranca.acidente.controlador;

import com.fabrica.ehs.seguranca.acidente.dominio.ParteCorpo;
import com.fabrica.ehs.seguranca.acidente.dto.AcidenteResponse;
import com.fabrica.ehs.seguranca.acidente.dto.AtualizarAnaliseHolisticaRequest;
import com.fabrica.ehs.seguranca.acidente.dto.RegistrarAcidenteRequest;
import com.fabrica.ehs.seguranca.acidente.servico.AcidenteServico;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AcidenteControlador {

    private final AcidenteServico acidenteServico;

    @GetMapping("/partes-corpo")
    public List<ParteCorpo> listarPartesCorpo() {
        return acidenteServico.listarPartesCorpo();
    }

    @PostMapping("/acidentes")
    @ResponseStatus(HttpStatus.CREATED)
    public AcidenteResponse registrarAcidente(@RequestBody @Valid RegistrarAcidenteRequest request) {
        return acidenteServico.registrar(request);
    }

    @PatchMapping("/acidentes/{id}/analise-holistica")
    public AcidenteResponse salvarAnaliseHolistica(
            @PathVariable UUID id,
            @RequestBody @Valid AtualizarAnaliseHolisticaRequest request) {
        return acidenteServico.registrarAnaliseHolistica(id, request);
    }

    @GetMapping("/acidentes")
    public List<AcidenteResponse> listarAcidentes() {
        return acidenteServico.listarTodos();
    }
}