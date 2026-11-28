package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Lote;

/**
 * Operaciones sobre los lotes de miel (la miel de una cosecha envasada en
 * frascos, con su código QR de origen). Respeta el permiso por apiario.
 */
public interface ILoteService {

    /**
     * Lista los lotes que el usuario puede ver.
     *
     * @return todos si es ADMIN; si es APICULTOR, solo los de su apiario
     */
    List<Lote> listar();

    /**
     * Busca un lote por su id.
     *
     * @param id id del lote
     * @return el lote, o null si no existe
     * @throws org.springframework.security.access.AccessDeniedException si el lote no es del apiario del usuario
     */
    Lote buscar(Integer id);

    /**
     * Busca un lote por su código, para la página pública de origen (/origen/{codigo}).
     * No pide sesión: cualquiera que escanee el QR puede verlo.
     *
     * @param codigo código del lote, por ejemplo "M-2026-024"
     * @return el lote, o null si no existe
     */
    Lote buscarPorCodigo(String codigo);

    /**
     * Crea el lote de una cosecha. Revisa que la cosecha no tenga lote y que
     * los frascos no sumen más miel que la cosecha.
     *
     * @param cosechaId       id de la cosecha
     * @param frascos         cuántos frascos se llenaron
     * @param gramosPorFrasco gramos de miel en cada frasco
     * @return el lote creado, con su código y estado "Disponible"
     * @throws NegocioException si la cosecha no existe, ya tiene lote o los datos no cuadran
     */
    Lote crearDesdeCosecha(Integer cosechaId, Integer frascos, Integer gramosPorFrasco);
}
