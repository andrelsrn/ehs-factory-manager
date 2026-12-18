package com.fabrica.ehs.saude.dominio;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "medical_record_entries")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EntradaProntuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_record_id", nullable = false)
    private ProntuarioMedico prontuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private ConsultaMedica consulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professional_id", nullable = false)
    private ProfissionalSaude profissional;

    @Enumerated(EnumType.STRING)
    @Column(name = "specialty", nullable = false, length = 50)
    private EspecialidadeMedica especialidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 40)
    private TipoEntradaProntuario tipoEntrada;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "structured_data", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> dadosEstruturados;

    @Enumerated(EnumType.STRING)
    @Column(name = "screening_result", length = 30)
    private ResultadoTriagem resultadoTriagem;

    @Column(name = "confidential_notes_encrypted", columnDefinition = "BYTEA")
    private byte[] anotacoesConfidenciais;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}