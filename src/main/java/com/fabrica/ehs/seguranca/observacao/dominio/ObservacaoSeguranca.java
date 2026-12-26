package com.fabrica.ehs.seguranca.observacao.dominio;

import com.fabrica.ehs.rh.dominio.SetorFabril;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "safety_observations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ObservacaoSeguranca {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "protocol_number", nullable = false, unique = true, length = 30)
    private String numeroProtocolo;

    @Column(name = "reporter_name", nullable = false, length = 150)
    private String nomeReportante;

    @Column(name = "reporter_matricula", nullable = false, length = 30)
    private String matriculaReportante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_sector_id", nullable = false)
    private SetorFabril setorTrabalho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "occurrence_sector_id", nullable = false)
    private SetorFabril setorOcorrencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "observation_type", nullable = false, length = 30)
    private TipoObservacao tipoObservacao;

    @Column(name = "selected_item", nullable = false, length = 150)
    private String itemSelecionado;

    @Column(name = "details", columnDefinition = "TEXT")
    private String detalhes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private StatusObservacao status = StatusObservacao.OPEN;

    @Column(name = "action_taken", columnDefinition = "TEXT")
    private String acaoTomada;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "resolved_at")
    private LocalDateTime resolvidoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}