package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Revision;
import com.colmenapro.dto.FiltroRevision;

/**
 * Operaciones sobre las revisiones (visitas a las colmenas). Respeta el permiso por apiario.
 */
public interface IRevisionService {

    /**
     * Lista las últimas 30 revisiones que el usuario puede ver.
     *
     * @return las revisiones más recientes
     */
    List<Revision> listarRecientes();

    /**
     * Filtro multicriterio por apiario, colmena, estado y fechas. Sin criterios
     * devuelve las últimas 30 revisiones.
     *
     * @param filtro criterios del filtro; los vacíos no filtran
     * @return las revisiones que cumplen todos los criterios, dentro de las que el usuario puede ver
     */
    List<Revision> filtrar(FiltroRevision filtro);

    /**
     * Lista las revisiones de una colmena.
     *
     * @param colmenaId id de la colmena
     * @return sus revisiones, de la más reciente a la más antigua
     * @throws org.springframework.security.access.AccessDeniedException si la colmena no es del apiario del usuario
     */
    List<Revision> listarPorColmena(Integer colmenaId);

    /**
     * Registra una revisión. Si es la más reciente de la colmena, actualiza el
     * estado, la reina y las plagas de la colmena (así cambia el color del panal).
     *
     * @param revision datos de la revisión
     * @throws NegocioException si la colmena ya no existe
     */
    void registrar(Revision revision);
}
