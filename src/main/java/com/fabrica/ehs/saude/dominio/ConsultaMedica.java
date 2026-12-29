package com.fabrica.ehs.saude.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import com.fabrica.ehs.rh.dominio.Colaborador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medical_appointments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConsultaMedica extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private ProfissionalSaude medico;

    @Enumerated(EnumType.STRING)
    @Column(name = "appointment_type", nullable = false, length = 30)
    private TipoConsulta tipoConsulta;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime agendadaPara;

    @Column(name = "expiration_date")
    private LocalDate dataVencimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "aso_result", length = 20)
    private ResultadoAso resultadoAso;

    @Column(name = "clinical_notes_encrypted", columnDefinition = "BYTEA")
    private byte[] prontuarioCriptografado;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StatusConsulta status = StatusConsulta.SCHEDULED;
}