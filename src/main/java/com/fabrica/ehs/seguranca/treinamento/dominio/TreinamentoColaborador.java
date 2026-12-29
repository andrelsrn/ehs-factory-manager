package com.fabrica.ehs.seguranca.treinamento.dominio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "employee_trainings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TreinamentoColaborador {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "training_id", nullable = false)
    private CatalogoTreinamento treinamento;

    @Column(name = "completion_date", nullable = false)
    private LocalDate dataRealizacao;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate dataVencimento;

    @Column(name = "instructor_name", length = 150)
    private String nomeInstrutor;

    @Column(name = "certificate_url", columnDefinition = "TEXT")
    private String urlCertificado;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private StatusTreinamento status = StatusTreinamento.VALID;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "updated_at")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() { this.criadoEm = LocalDateTime.now(); }

    @PreUpdate
    protected void aoAtualizar() { this.atualizadoEm = LocalDateTime.now(); }
}