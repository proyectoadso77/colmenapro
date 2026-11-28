package com.colmenapro.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Apiario;

public interface ApiarioDao extends CrudRepository<Apiario, Integer> {

    List<Apiario> findAllByOrderByNombreAsc();
}
