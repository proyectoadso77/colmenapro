package com.colmenapro.service;

import java.math.BigDecimal;
import java.util.List;

import com.colmenapro.domain.Apiario;

/**
 * Datos de la página de apiarios: una tarjeta por apiario y los totales.
 *
 * @param tarjetas      una tarjeta por apiario
 * @param totalColmenas colmenas de todos los apiarios
 * @param kilosTotal    kilos cosechados en los últimos 30 días, sumando todos los apiarios
 */
public record ListadoApiarios(List<Tarjeta> tarjetas, int totalColmenas, BigDecimal kilosTotal) {

    /**
     * Resumen de un apiario.
     *
     * @param apiario    el apiario
     * @param total      colmenas del apiario
     * @param sanas      colmenas en estado SANA
     * @param atencion   colmenas en REVISAR o RIESGO
     * @param sinRevisar colmenas sin revisión en más de 15 días
     * @param kilos30    kilos cosechados en los últimos 30 días
     */
    public record Tarjeta(Apiario apiario, int total, int sanas, int atencion, int sinRevisar, BigDecimal kilos30) {
    }
}
