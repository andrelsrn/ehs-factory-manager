package com.fabrica.ehs.saude.dominio;

import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.seguranca.acidente.dominio.Acidente;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sick_leaves")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Afastamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Acidente acidente;

    @Column(name = "start_date", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "end_date", nullable = false)
    private LocalDate dataFim;

    @Column(name = "total_days", nullable = false)
    private Integer totalDias;

    @Column(name = "icd10_code", length = 10)
    private String codigoCid10;

    // Coluna gerada automaticamente pelo PostgreSQL (total_days > 15)
    @Column(name = "inss_referral", insertable = false, updatable = false)
    private Boolean encaminhamentoInss;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}