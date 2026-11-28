package com.colmenapro.service;

import java.math.BigDecimal;
import java.util.List;

import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;

/**
 * Todo lo que muestra el panel de un apiario: el apiario, sus colmenas en filas
 * para el panal, conteos por estado, kilos, colmena seleccionada, últimas cosechas
 * y colmenas que necesitan visita. Lo arma {@link ResumenService#panel(Integer, Integer)}.
 */
public record ResumenPanel(
        Apiario apiario,
        List<List<Colmena>> filas,
        int total,
        int sanas,
        int revisar,
        int riesgo,
        int sinRevisar,
        int porcentajeSanas,
        BigDecimal kilos30,
        Colmena seleccionada,
        BigDecimal kilosSeleccionada,
        List<BarraCosecha> barras,
        List<Colmena> pendientes) {

    /**
     * Una barra del gráfico "Cada cosecha cuenta".
     *
     * @param codigo     código de la cosecha
     * @param fecha      fecha de la cosecha
     * @param kg         kilos cosechados
     * @param porcentaje alto de la barra (100 = la cosecha más grande)
     */
    public record BarraCosecha(String codigo, java.time.LocalDate fecha, BigDecimal kg, int porcentaje) {
    }

    /**
     * @return un resumen sin apiario, para cuando el usuario todavía no tiene apiarios
     */
    public static ResumenPanel vacio() {
        return new ResumenPanel(null, List.of(), 0, 0, 0, 0, 0, 0, BigDecimal.ZERO, null, BigDecimal.ZERO,
                List.of(), List.of());
    }
}
