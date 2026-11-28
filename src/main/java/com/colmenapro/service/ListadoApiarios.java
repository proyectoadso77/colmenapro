package com.colmenapro.service;

import java.math.BigDecimal;
import java.util.List;

import com.colmenapro.domain.Apiario;

public record ListadoApiarios(List<Tarjeta> tarjetas, int totalColmenas, BigDecimal kilosTotal) {

    public record Tarjeta(Apiario apiario, int total, int sanas, int atencion, int sinRevisar, BigDecimal kilos30) {
    }
}
