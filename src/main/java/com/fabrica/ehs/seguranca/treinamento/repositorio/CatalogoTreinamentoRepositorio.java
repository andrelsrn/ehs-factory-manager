package com.fabrica.ehs.seguranca.treinamento.repositorio;

import com.fabrica.ehs.seguranca.treinamento.dominio.CatalogoTreinamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CatalogoTreinamentoRepositorio extends JpaRepository<CatalogoTreinamento, UUID> {
    List<CatalogoTreinamento> findByAtivoTrueOrderByCodigoNrAsc();
}