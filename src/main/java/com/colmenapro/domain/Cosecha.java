package com.colmenapro.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cosecha")
public class Cosecha implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private String codigo;

    @ManyToOne
    @JoinColumn(name = "apiario_id")
    private Apiario apiario;

    @NotNull(message = "Selecciona la colmena de origen")
    @ManyToOne(optional = false)
    @JoinColumn(name = "colmena_id")
    private Colmena colmena;

    @NotNull(message = "Escribe la fecha de cosecha")
    @PastOrPresent(message = "La fecha no puede ser futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Escribe el peso neto")
    @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
    @DecimalMax(value = "5000", message = "Revisa el peso")
    @Column(precision = 8, scale = 1)
    private BigDecimal pesoKg;

    private String tipoMiel = "Multifloral";

    @DecimalMin(value = "0", message = "La humedad no puede ser negativa")
    @DecimalMax(value = "100", message = "La humedad no puede pasar de 100 %")
    @Column(precision = 4, scale = 1)
    private BigDecimal humedad;

    @Column(length = 500)
    private String observaciones;

    @OneToOne(mappedBy = "cosecha", fetch = FetchType.EAGER)
    private Lote lote;
}
