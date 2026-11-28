package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Colmena;

/**
 * Operaciones sobre las colmenas. Cada método revisa que la colmena sea de un
 * apiario que el usuario puede ver (ver {@link Acceso}).
 */
public interface IColmenaService {

    /**
     * Lista las colmenas que el usuario puede ver, ordenadas por código.
     *
     * @return todas si es ADMIN; si es APICULTOR, solo las de su apiario
     */
    List<Colmena> listarTodas();

    /**
     * Lista las colmenas de un apiario.
     *
     * @param apiarioId id del apiario
     * @return las colmenas del apiario ordenadas por código
     * @throws org.springframework.security.access.AccessDeniedException si el apiario no es del usuario
     */
    List<Colmena> listarPorApiario(Integer apiarioId);

    /**
     * Busca una colmena por su id.
     *
     * @param id id de la colmena
     * @return la colmena, o null si no existe
     * @throws org.springframework.security.access.AccessDeniedException si la colmena no es del apiario del usuario
     */
    Colmena buscar(Integer id);

    /**
     * Revisa si ya hay otra colmena con el mismo código en el apiario.
     *
     * @param apiarioId id del apiario
     * @param codigo    código a revisar (por ejemplo "C-08")
     * @param idActual  id de la colmena que se está editando (null si es nueva), para no contarla
     * @return true si el código ya está en uso
     */
    boolean existeCodigo(Integer apiarioId, String codigo, Integer idActual);

    /**
     * Crea o actualiza una colmena. Al crear, el estado inicial es SANA; al
     * editar, el estado, la reina y las plagas no cambian (los cambia una revisión).
     *
     * @param colmena datos de la colmena
     * @throws org.springframework.security.access.AccessDeniedException si el apiario no es del usuario
     */
    void guardar(Colmena colmena);

    /**
     * Elimina una colmena que no tenga revisiones ni cosechas.
     *
     * @param id id de la colmena
     * @throws NegocioException si la colmena no existe o ya tiene revisiones o cosechas
     */
    void eliminar(Integer id);
}
