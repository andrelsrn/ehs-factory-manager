package com.fabrica.ehs.seguranca.epi.servico;

import com.fabrica.ehs.comum.excecao.RegraNegocioException;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.StatusColaborador;
import com.fabrica.ehs.rh.repositorio.ColaboradorRepositorio;
import com.fabrica.ehs.seguranca.epi.dominio.EntregaEpi;
import com.fabrica.ehs.seguranca.epi.dominio.Epi;
import com.fabrica.ehs.seguranca.epi.dto.CadastrarEpiRequest;
import com.fabrica.ehs.seguranca.epi.dto.EntregaEpiResponse;
import com.fabrica.ehs.seguranca.epi.dto.RegistrarEntregaEpiRequest;
import com.fabrica.ehs.seguranca.epi.repositorio.EntregaEpiRepositorio;
import com.fabrica.ehs.seguranca.epi.repositorio.EpiRepositorio;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EpiServico {

    private final EpiRepositorio epiRepositorio;
    private final EntregaEpiRepositorio entregaRepositorio;
    private final ColaboradorRepositorio colaboradorRepositorio;

    @Transactional
    public Epi cadastrarEpi(CadastrarEpiRequest request) {
        Epi epi = Epi.builder()
                .nome(request.nome())
                .numeroCa(request.numeroCa())
                .validadeCa(request.validadeCa())
                .vidaUtilDias(request.vidaUtilDias())
                .quantidadeEstoque(request.quantidadeEstoque())
                .build();
        return epiRepositorio.save(epi);
    }

    @Transactional(readOnly = true)
    public List<Epi> listarCatalogo() {
        return epiRepositorio.findAll();
    }

    @Transactional
    public EntregaEpiResponse registrarEntrega(RegistrarEntregaEpiRequest request) {
        Colaborador colaborador = colaboradorRepositorio.findById(request.colaboradorId())
                .orElseThrow(() -> new EntityNotFoundException("Colaborador não encontrado."));

        if (colaborador.getStatus() == StatusColaborador.TERMINATED) {
            throw new RegraNegocioException("COLABORADOR_DESLIGADO", "Não é permitido entregar EPI para colaborador desligado.");
        }

        Epi epi = epiRepositorio.findById(request.epiId())
                .orElseThrow(() -> new EntityNotFoundException("EPI não encontrado no catálogo."));

        // Regra NR-06: Bloqueia entrega se o Certificado de Aprovação (CA) estiver vencido
        if (epi.isCaVencido()) {
            throw new RegraNegocioException("CA_VENCIDO",
                    "Entrega bloqueada: o CA " + epi.getNumeroCa() + " venceu em " + epi.getValidadeCa());
        }

        if (epi.getQuantidadeEstoque() < request.quantidade()) {
            throw new RegraNegocioException("ESTOQUE_INSUFICIENTE",
                    "Estoque insuficiente. Disponível: " + epi.getQuantidadeEstoque());
        }

        epi.baixarEstoque(request.quantidade());
        epiRepositorio.save(epi);

        LocalDateTime agora = LocalDateTime.now();
        String hashAssinatura = gerarHashAssinatura(colaborador, epi, agora, request.tokenAssinaturaColaborador());

        EntregaEpi entrega = EntregaEpi.builder()
                .colaborador(colaborador)
                .epi(epi)
                .quantidade(request.quantidade())
                .dataEntrega(agora)
                .dataPrevistaTroca(agora.toLocalDate().plusDays(epi.getVidaUtilDias()))
                .hashAssinaturaDigital(hashAssinatura)
                .motivoEntrega(request.motivoEntrega())
                .build();

        return EntregaEpiResponse.de(entregaRepositorio.save(entrega));
    }

    @Transactional(readOnly = true)
    public List<EntregaEpiResponse> listarVencendoNosProximosDias(int dias) {
        LocalDate dataLimite = LocalDate.now().plusDays(dias);
        return entregaRepositorio.buscarVencendoAte(dataLimite).stream()
                .map(EntregaEpiResponse::de)
                .toList();
    }

    private String gerarHashAssinatura(Colaborador c, Epi epi, LocalDateTime dataHora, String token) {
        try {
            String payload = c.getId() + "|" + c.getCpf() + "|" + epi.getNumeroCa() + "|" + dataHora + "|" + token;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", e);
        }
    }
}