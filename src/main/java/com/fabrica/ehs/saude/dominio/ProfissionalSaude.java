package com.fabrica.ehs.saude.dominio;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medical_staff")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProfissionalSaude {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String nomeCompleto;

    @Column(name = "license_number", nullable = false, unique = true, length = 30)
    private String registroConselho; // CRM ou COREN

    @Enumerated(EnumType.STRING)
    @Column(name = "specialty", nullable = false, length = 50)
    private EspecialidadeMedica especialidade;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}