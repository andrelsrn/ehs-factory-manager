package com.fabrica.ehs.notificacao.dominio;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notification_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LogNotificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference_type", nullable = false, length = 30)
    private String tipoReferencia; // ASO_EXPIRATION

    @Column(name = "reference_id", nullable = false)
    private UUID referenciaId;

    @Column(name = "recipient_email", nullable = false, length = 150)
    private String emailDestinatario;

    @Column(name = "alert_stage", nullable = false, length = 30)
    private String estagioAlerta; // DAYS_30, DAYS_15, DAYS_7, EXPIRED

    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime enviadoEm;

    @PrePersist
    protected void aoCriar() { this.enviadoEm = LocalDateTime.now(); }
}