package com.colmenapro.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.colmenapro.domain.Usuario;

public interface UsuarioDao extends CrudRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    /** Para revisar que el usuario no exista ya, sin importar mayúsculas ("Ana" y "ana"). */
    Optional<Usuario> findByUsernameIgnoreCase(String username);

    long countByApiarioId(Integer apiarioId);

    List<Usuario> findAllByOrderByNombreAsc();

    /** Cuántos usuarios activos tienen un perfil, por ejemplo cuántos ADMIN activos quedan. */
    long countByPerfilNombreAndActivoTrue(String perfil);
}
