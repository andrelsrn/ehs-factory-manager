package com.fabrica.ehs.seguranca.kaizen.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "safety_kaizens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KaizenSeguranca extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "title", nullable = false, length = 150)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Colaborador autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id", nullable = false)
    private SetorFabril setor;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private CategoriaKaizen categoria;

    @Column(name = "ergonomic_score_before")
    private Integer pontuacaoErgonomicaAntes;

    @Column(name = "ergonomic_score_after")
    private Integer pontuacaoErgonomicaDepois;

    @Column(name = "before_image_url", columnDefinition = "TEXT")
    private String urlImagemAntes;

    @Column(name = "after_image_url", columnDefinition = "TEXT")
    private String urlImagemDepois;

    @Column(name = "problem_description", nullable = false, columnDefinition = "TEXT")
    private String descricaoProblema;

    @Column(name = "solution_implemented", nullable = false, columnDefinition = "TEXT")
    private String solucaoImplementada;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private StatusKaizen status = StatusKaizen.PENDING_REVIEW;

    public Integer calcularReducaoRiscoErgonomico() {
        if (pontuacaoErgonomicaAntes != null && pontuacaoErgonomicaDepois != null) {
            return pontuacaoErgonomicaAntes - pontuacaoErgonomicaDepois;
        }
        return null;
    }
}