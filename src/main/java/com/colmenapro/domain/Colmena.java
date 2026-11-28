package com.colmenapro.domain;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "colmena", uniqueConstraints = @UniqueConstraint(columnNames = { "apiario_id", "codigo" }))
public class Colmena implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int DIAS_SIN_REVISAR = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Escribe el código de la colmena")
    private String codigo;

    @NotNull(message = "Selecciona el apiario")
    @ManyToOne(optional = false)
    @JoinColumn(name = "apiario_id")
    private Apiario apiario;

    private String tipo = "Langstroth";

    @Min(value = 1, message = "Mínimo 1 cuadro")
    @Max(value = 30, message = "Máximo 30 cuadros")
    private Integer cuadros = 10;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInstalacion;

    private String estado = "SANA";

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ultimaRevision;

    private Boolean reinaPresente = Boolean.TRUE;

    private Integer reinaAnio;

    private String plagas;

    public String getEstadoVisual() {
        if (ultimaRevision == null || ultimaRevision.isBefore(LocalDate.now().minusDays(DIAS_SIN_REVISAR))) {
            return "SIN_REVISAR";
        }
        return estado == null ? "SANA" : estado;
    }

    public String getClaseEstado() {
        return switch (getEstadoVisual()) {
            case "SANA" -> "sana";
            case "REVISAR" -> "revisar";
            case "RIESGO" -> "riesgo";
            default -> "sinrev";
        };
    }

    public String getEstadoTexto() {
        return switch (getEstadoVisual()) {
            case "SANA" -> "Sana";
            case "REVISAR" -> "Revisar";
            case "RIESGO" -> "En riesgo";
            default -> "Sin revisar +15 d";
        };
    }

    public String getMotivo() {
        return switch (getEstadoVisual()) {
            case "RIESGO" -> (plagas == null || plagas.isBlank()) ? "En riesgo" : "En riesgo · " + plagas;
            case "REVISAR" -> (plagas == null || plagas.isBlank()) ? "Necesita una revisión" : "Revisar · " + plagas;
            case "SIN_REVISAR" -> "Más de " + DIAS_SIN_REVISAR + " días sin revisión";
            default -> "Sana";
        };
    }

    public String getReinaTexto() {
        if (Boolean.TRUE.equals(reinaPresente)) {
            return reinaAnio == null ? "Presente" : "Presente · " + reinaAnio;
        }
        return "No se vio en la última revisión";
    }

    public String getPlagasTexto() {
        return (plagas == null || plagas.isBlank()) ? "Sin presencia" : plagas;
    }
}
