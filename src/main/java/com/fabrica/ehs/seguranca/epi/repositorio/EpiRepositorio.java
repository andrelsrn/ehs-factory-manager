package com.fabrica.ehs.seguranca.epi.repositorio;

import com.fabrica.ehs.seguranca.epi.dominio.Epi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EpiRepositorio extends JpaRepository<Epi, UUID> {
}