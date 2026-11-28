package com.colmenapro.domain;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "revision")
public class Revision implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "Selecciona la colmena")
    @ManyToOne(optional = false)
    @JoinColumn(name = "colmena_id")
    private Colmena colmena;

    @NotNull(message = "Escribe la fecha")
    @PastOrPresent(message = "La fecha no puede ser futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotEmpty(message = "Elige el estado general")
    private String estado;

    private Boolean reinaPresente = Boolean.TRUE;

    private String plagas;

    private String tratamiento;

    @Column(length = 500)
    private String notas;

    public String getClaseEstado() {
        return "SANA".equals(estado) ? "sana" : "RIESGO".equals(estado) ? "riesgo" : "revisar";
    }

    public String getEstadoTexto() {
        return "SANA".equals(estado) ? "Sana" : "RIESGO".equals(estado) ? "En riesgo" : "Revisar";
    }
}
