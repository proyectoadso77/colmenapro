package com.colmenapro.dao;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Usuario;

public interface UsuarioDao extends CrudRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    long countByApiarioId(Integer apiarioId);
}
