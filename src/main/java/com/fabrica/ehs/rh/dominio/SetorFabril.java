package com.fabrica.ehs.rh.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "factory_sectors")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SetorFabril extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String nome;

    @Column(name = "risk_grade", nullable = false)
    private Integer grauRisco;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean ativo = true;
}