package com.fabrica.ehs.seguranca.acidente.dominio;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "body_parts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ParteCorpo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "esocial_code", nullable = false, unique = true, length = 15)
    private String codigoEsocial;

    @Column(name = "name", nullable = false, length = 100)
    private String nome;

    @Column(name = "anatomical_group", nullable = false, length = 50)
    private String grupoAnatomico;
}