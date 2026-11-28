package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Apiario;

/**
 * Operaciones sobre los apiarios (lugares donde están las colmenas).
 * Respeta el permiso por apiario: el administrador ve todos y el apicultor
 * solo el que tiene asignado.
 */
public interface IApiarioService {

    /**
     * Lista los apiarios que el usuario puede ver, ordenados por nombre.
     *
     * @return todos los apiarios si es ADMIN; si es APICULTOR, solo el suyo
     */
    List<Apiario> listar();

    /**
     * Busca un apiario por su id.
     *
     * @param id id del apiario
     * @return el apiario, o null si no existe
     * @throws org.springframework.security.access.AccessDeniedException si el apiario no es del usuario
     */
    Apiario buscar(Integer id);

    /**
     * Crea o actualiza un apiario. Si no tiene fecha de creación, pone la de hoy.
     *
     * @param apiario datos del apiario
     */
    void guardar(Apiario apiario);

    /**
     * Elimina un apiario que no tenga colmenas ni usuarios asignados.
     *
     * @param id id del apiario
     * @throws NegocioException si el apiario todavía tiene colmenas o usuarios
     */
    void eliminar(Integer id);
}
