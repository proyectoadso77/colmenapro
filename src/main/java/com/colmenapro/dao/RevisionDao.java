package com.colmenapro.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Revision;

public interface RevisionDao extends CrudRepository<Revision, Integer> {

    long countByColmenaId(Integer colmenaId);

    List<Revision> findByColmenaIdOrderByFechaDescIdDesc(Integer colmenaId);

    List<Revision> findTop30ByOrderByFechaDescIdDesc();

    List<Revision> findAllByOrderByFechaDescIdDesc();

    List<Revision> findByColmenaApiarioIdOrderByFechaDescIdDesc(Integer apiarioId);

    List<Revision> findTop30ByColmenaApiarioIdOrderByFechaDescIdDesc(Integer apiarioId);

    List<Revision> findTop10ByColmenaApiarioIdOrderByFechaDescIdDesc(Integer apiarioId);
}
