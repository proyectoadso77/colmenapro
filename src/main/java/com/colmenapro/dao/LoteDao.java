package com.colmenapro.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Lote;

public interface LoteDao extends CrudRepository<Lote, Integer> {

    List<Lote> findAllByOrderByFechaCreacionDescIdDesc();

    Optional<Lote> findByCodigo(String codigo);

    Optional<Lote> findByCosechaId(Integer cosechaId);
}
