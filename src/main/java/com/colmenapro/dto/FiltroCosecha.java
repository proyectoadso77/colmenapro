package com.colmenapro.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;

/**
 * Criterios del filtro multicriterio de cosechas. Llegan por GET desde el
 * formulario de filtros (por ejemplo /cosechas?apiario=1&amp;desde=2026-11-01).
 * Cada criterio vacío (null) significa "no filtrar por este dato".
 */
@Getter
@Setter
public class FiltroCosecha {

    private Integer apiario;

    private Integer colmena;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    private String tipoMiel;

    /** Pendiente de lote: null = todas, true = solo sin lote, false = solo con lote. */
    private Boolean sinLote;

    /**
     * @return true si el usuario escribió al menos un criterio (sirve para mostrar
     *         "N de M cosechas cumplen el filtro" o "Sin filtros" en el Excel)
     */
    public boolean isActivo() {
        return apiario != null || colmena != null || desde != null || hasta != null
                || (tipoMiel != null && !tipoMiel.isBlank()) || sinLote != null;
    }
}
