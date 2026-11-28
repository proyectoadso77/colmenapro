package com.colmenapro.service;

import java.math.BigDecimal;
import java.util.List;

import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;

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

    public record BarraCosecha(String codigo, java.time.LocalDate fecha, BigDecimal kg, int porcentaje) {
    }

    public static ResumenPanel vacio() {
        return new ResumenPanel(null, List.of(), 0, 0, 0, 0, 0, 0, BigDecimal.ZERO, null, BigDecimal.ZERO,
                List.of(), List.of());
    }
}
