package com.fabrica.ehs.seguranca.treinamento.dominio;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "training_catalog")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CatalogoTreinamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String nome;

    @Column(name = "nr_code", nullable = false, length = 20)
    private String codigoNr;

    @Column(name = "validity_months", nullable = false)
    private Integer validadeMeses;

    @Column(name = "workload_hours", nullable = false)
    private Integer cargaHorariaHoras;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "updated_at")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() { this.criadoEm = LocalDateTime.now(); }

    @PreUpdate
    protected void aoAtualizar() { this.atualizadoEm = LocalDateTime.now(); }
}