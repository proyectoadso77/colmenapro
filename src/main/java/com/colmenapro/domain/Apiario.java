package com.colmenapro.domain;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "apiario")
public class Apiario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Escribe el nombre del apiario")
    private String nombre;

    @NotEmpty(message = "Escribe el municipio")
    private String municipio;

    private String departamento;

    private String vereda;

    @Min(value = 0, message = "La altitud no puede ser negativa")
    @Max(value = 6000, message = "Revisa la altitud")
    private Integer altitud;

    private String floracion;

    private String responsable;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaCreacion;
}
