package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Cosecha;
import com.colmenapro.dto.FiltroCosecha;

/**
 * Operaciones sobre las cosechas de miel. Respeta el permiso por apiario.
 */
public interface ICosechaService {

    /**
     * Lista las cosechas que el usuario puede ver, de la más reciente a la más antigua.
     *
     * @return todas si es ADMIN; si es APICULTOR, solo las de su apiario
     */
    List<Cosecha> listar();

    /**
     * Filtro multicriterio: aplica solo los criterios que vienen llenos
     * (apiario, colmena, fechas, tipo de miel y si tiene lote).
     *
     * @param filtro criterios del filtro; los vacíos no filtran
     * @return las cosechas que cumplen todos los criterios, dentro de las que el usuario puede ver
     */
    List<Cosecha> filtrar(FiltroCosecha filtro);

    /**
     * Lista las cosechas de una colmena.
     *
     * @param colmenaId id de la colmena
     * @return sus cosechas, de la más reciente a la más antigua
     * @throws org.springframework.security.access.AccessDeniedException si la colmena no es del apiario del usuario
     */
    List<Cosecha> listarPorColmena(Integer colmenaId);

    /**
     * Lista las cosechas que todavía no tienen lote, para crearles uno.
     *
     * @return las cosechas sin lote que el usuario puede ver
     */
    List<Cosecha> listarSinLote();

    /**
     * Busca una cosecha por su id.
     *
     * @param id id de la cosecha
     * @return la cosecha, o null si no existe
     * @throws org.springframework.security.access.AccessDeniedException si la cosecha no es del apiario del usuario
     */
    Cosecha buscar(Integer id);

    /**
     * Registra una cosecha nueva. Toma el apiario de la colmena y le asigna el
     * siguiente código (COS-001, COS-002...).
     *
     * @param cosecha datos de la cosecha
     * @throws NegocioException si la colmena ya no existe
     */
    void guardar(Cosecha cosecha);
}
