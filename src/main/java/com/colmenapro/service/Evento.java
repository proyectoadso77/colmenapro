package com.colmenapro.service;

import java.time.LocalDate;

public record Evento(LocalDate fecha, String titulo, String detalle, String nota) {
}
