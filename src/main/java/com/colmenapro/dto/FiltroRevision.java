package com.colmenapro.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;

/**
 * Criterios del filtro multicriterio de revisiones. Llegan por GET desde el
 * formulario de filtros. Cada criterio vacío (null) significa "no filtrar".
 */
@Getter
@Setter
public class FiltroRevision {

    private Integer apiario;

    private Integer colmena;

    /** SANA, REVISAR o RIESGO. */
    private String estado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    /**
     * @return true si el usuario escribió al menos un criterio; si es false se
     *         muestran las últimas 30 revisiones
     */
    public boolean isActivo() {
        return apiario != null || colmena != null || (estado != null && !estado.isBlank()) || desde != null
                || hasta != null;
    }
}
