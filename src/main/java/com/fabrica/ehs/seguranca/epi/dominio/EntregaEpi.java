package com.fabrica.ehs.seguranca.epi.dominio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ppe_deliveries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EntregaEpi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ppe_id", nullable = false)
    private Epi epi;

    @Column(name = "quantity", nullable = false)
    private Integer quantidade;

    @Column(name = "delivery_date", nullable = false)
    private LocalDateTime dataEntrega;

    @Column(name = "expected_replacement_date", nullable = false)
    private LocalDate dataPrevistaTroca;

    @Column(name = "digital_signature_hash", nullable = false, length = 64)
    private String hashAssinaturaDigital;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_reason", nullable = false, length = 50)
    private MotivoEntregaEpi motivoEntrega;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}