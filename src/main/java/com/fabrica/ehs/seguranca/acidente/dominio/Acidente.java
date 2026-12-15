package com.fabrica.ehs.seguranca.acidente.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import com.fabrica.ehs.rh.dominio.Colaborador;
import com.fabrica.ehs.rh.dominio.SetorFabril;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incidents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Acidente extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "protocol_number", nullable = false, unique = true, length = 30)
    private String numeroProtocolo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Colaborador colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "occurrence_sector_id", nullable = false)
    private SetorFabril setorOcorrencia;

    @Column(name = "occurrence_datetime", nullable = false)
    private LocalDateTime dataHoraOcorrencia;

    @Column(name = "tenure_days_at_incident", nullable = false)
    private Integer diasCasaNoAcidente;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_type", nullable = false, length = 30)
    private TipoAcidente tipoAcidente;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 30)
    private GravidadeAcidente gravidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "body_part_id")
    private ParteCorpo parteCorpo;

    @Column(name = "cat_number", length = 30)
    private String numeroCat;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "holistic_analysis", columnDefinition = "jsonb")
    private AnaliseHolistica analiseHolistica;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private StatusAcidente status = StatusAcidente.UNDER_INVESTIGATION;
}