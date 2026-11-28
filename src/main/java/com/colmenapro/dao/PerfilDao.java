package com.colmenapro.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Perfil;

public interface PerfilDao extends CrudRepository<Perfil, Integer> {

    Optional<Perfil> findByNombre(String nombre);

    List<Perfil> findAllByOrderByNombreAsc();
}
