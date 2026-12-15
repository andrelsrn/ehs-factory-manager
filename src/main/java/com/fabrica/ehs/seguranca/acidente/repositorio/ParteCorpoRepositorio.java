package com.fabrica.ehs.seguranca.acidente.repositorio;

import com.fabrica.ehs.seguranca.acidente.dominio.ParteCorpo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ParteCorpoRepositorio extends JpaRepository<ParteCorpo, UUID> {
    List<ParteCorpo> findAllByOrderByGrupoAnatomicoAscNomeAsc();
}