package com.fabrica.ehs.saude.dominio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medical_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProntuarioMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Colaborador colaborador;

    @Column(name = "allergies", columnDefinition = "TEXT")
    private String alergias;

    @Column(name = "blood_type", length = 5)
    private String tipoSanguineo;

    @Column(name = "emergency_contact", length = 150)
    private String contatoEmergencia;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "updated_at")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }
}