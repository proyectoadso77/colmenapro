package com.colmenapro.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Colmena;

public interface ColmenaDao extends CrudRepository<Colmena, Integer> {

    List<Colmena> findAllByOrderByCodigoAsc();

    List<Colmena> findByApiarioIdOrderByCodigoAsc(Integer apiarioId);

    Optional<Colmena> findByApiarioIdAndCodigo(Integer apiarioId, String codigo);

    long countByApiarioId(Integer apiarioId);
}
