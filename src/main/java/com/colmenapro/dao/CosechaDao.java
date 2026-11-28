package com.colmenapro.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.colmenapro.domain.Cosecha;

public interface CosechaDao extends CrudRepository<Cosecha, Integer> {

    long countByColmenaId(Integer colmenaId);

    List<Cosecha> findAllByOrderByFechaDescIdDesc();

    List<Cosecha> findByColmenaIdOrderByFechaDescIdDesc(Integer colmenaId);

    List<Cosecha> findTop6ByApiarioIdOrderByFechaDescIdDesc(Integer apiarioId);

    List<Cosecha> findTop10ByApiarioIdOrderByFechaDescIdDesc(Integer apiarioId);

    @Query("select c.codigo from Cosecha c where c.codigo like 'COS-%'")
    List<String> codigosCOS();

    @Query("select c from Cosecha c where not exists (select l.id from Lote l where l.cosecha = c) order by c.fecha desc, c.id desc")
    List<Cosecha> findSinLote();

    @Query("select coalesce(sum(c.pesoKg), 0) from Cosecha c where c.apiario.id = :apiarioId and c.fecha >= :desde")
    BigDecimal kilosDesdeApiario(@Param("apiarioId") Integer apiarioId, @Param("desde") LocalDate desde);

    @Query("select coalesce(sum(c.pesoKg), 0) from Cosecha c where c.colmena.id = :colmenaId and c.fecha >= :desde")
    BigDecimal kilosDesdeColmena(@Param("colmenaId") Integer colmenaId, @Param("desde") LocalDate desde);
}
