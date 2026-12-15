package com.fabrica.ehs.rh.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Colaborador extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String matricula;

    @Column(name = "full_name", nullable = false, length = 150)
    private String nomeCompleto;

    @Column(name = "cpf", nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(name = "hire_date", nullable = false)
    private LocalDate dataAdmissao;

    @Column(name = "job_title", nullable = false, length = 100)
    private String cargo;

    @Column(name = "shift", nullable = false, length = 30)
    private String turno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id", nullable = false)
    private SetorFabril setor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StatusColaborador status = StatusColaborador.ACTIVE;

    public int calcularDiasDeCasaEm(LocalDate dataReferencia) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(this.dataAdmissao, dataReferencia));
    }
}