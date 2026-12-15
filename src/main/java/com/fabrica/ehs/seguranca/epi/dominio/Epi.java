package com.fabrica.ehs.seguranca.epi.dominio;

import com.fabrica.ehs.comum.dominio.EntidadeAuditavel;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "ppe_catalog")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Epi extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 120)
    private String nome;

    @Column(name = "ca_number", nullable = false, length = 20)
    private String numeroCa;

    @Column(name = "ca_expiration_date", nullable = false)
    private LocalDate validadeCa;

    @Column(name = "default_lifespan_days", nullable = false)
    private Integer vidaUtilDias;

    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer quantidadeEstoque = 0;

    public boolean isCaVencido() {
        return this.validadeCa.isBefore(LocalDate.now());
    }

    public void baixarEstoque(int quantidade) {
        if (this.quantidadeEstoque < quantidade) {
            throw new IllegalStateException("Estoque insuficiente para o EPI: " + this.nome);
        }
        this.quantidadeEstoque -= quantidade;
    }
}