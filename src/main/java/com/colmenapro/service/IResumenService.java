package com.colmenapro.service;

import java.util.List;

/**
 * Arma los resúmenes que muestran el panel y las páginas de apiarios:
 * conteo de colmenas por estado, kilos cosechados y actividad reciente.
 */
public interface IResumenService {

    /**
     * Datos del panel de un apiario: colmenas por estado, panal, kilos de los
     * últimos 30 días, últimas cosechas y colmenas que necesitan visita.
     *
     * @param apiarioId apiario a mostrar; si es null o no es del usuario, se usa el primero que puede ver
     * @param colmenaId colmena seleccionada en el panal, o null
     * @return el resumen del panel, o uno vacío si el usuario no tiene apiarios
     */
    ResumenPanel panel(Integer apiarioId, Integer colmenaId);

    /**
     * Tarjetas de la página de apiarios, con totales.
     *
     * @return una tarjeta por cada apiario que el usuario puede ver
     */
    ListadoApiarios apiarios();

    /**
     * Actividad reciente de un apiario: mezcla revisiones y cosechas y deja las
     * 5 más recientes, de la más nueva a la más vieja.
     *
     * @param apiarioId id del apiario
     * @return hasta 5 eventos recientes
     * @throws org.springframework.security.access.AccessDeniedException si el apiario no es del usuario
     */
    List<Evento> actividad(Integer apiarioId);
}
