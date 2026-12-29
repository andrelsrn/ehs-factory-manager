package com.fabrica.ehs.notificacao.repositorio;

import com.fabrica.ehs.notificacao.dominio.LogNotificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LogNotificacaoRepositorio extends JpaRepository<LogNotificacao, UUID> {
    boolean existsByTipoReferenciaAndReferenciaIdAndEstagioAlertaAndEmailDestinatario(
            String tipoReferencia, UUID referenciaId, String estagioAlerta, String emailDestinatario
    );
}