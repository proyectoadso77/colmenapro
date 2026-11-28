package com.colmenapro.service;

import java.time.LocalDate;

/**
 * Un hecho de la actividad reciente de un apiario (una revisión o una cosecha).
 *
 * @param fecha   día del evento
 * @param titulo  por ejemplo "Cosecha COS-024"
 * @param detalle por ejemplo "C-08 · 18 kg"
 * @param nota    texto corto adicional, por ejemplo "Lista para crear lote"
 */
public record Evento(LocalDate fecha, String titulo, String detalle, String nota) {
}
