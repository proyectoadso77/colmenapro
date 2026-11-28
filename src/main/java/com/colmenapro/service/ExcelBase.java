package com.colmenapro.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Usuario;

/**
 * Base de los servicios que generan reportes en Excel (lotes, cosechas y
 * revisiones). Reúne lo que todos necesitan de Spring: quién genera el reporte,
 * su alcance (un apiario o todos) y el nombre del archivo con la fecha. El
 * diseño de la hoja está en {@link ExcelPlantilla}.
 */
public abstract class ExcelBase {

    /** Zona horaria de Colombia, para la fecha del reporte y del nombre del archivo. */
    protected static final ZoneId ZONA = ZoneId.of("America/Bogota");

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private UsuarioDao usuarioDao;

    @Autowired
    protected Acceso acceso;

    /**
     * Nombre del archivo con la fecha de hoy, por ejemplo cosechas_colmenapro_2026-11-27.xlsx.
     *
     * @param prefijo inicio del nombre ("lotes", "cosechas" o "revisiones")
     * @return el nombre del archivo
     */
    protected String nombreArchivo(String prefijo) {
        return prefijo + "_colmenapro_" + LocalDate.now(ZONA) + ".xlsx";
    }

    /**
     * Texto "Generado el dd/mm/yyyy hh:mm por Nombre · Apiario X" (o "· Todos los
     * apiarios" si es administrador), con el usuario de la sesión actual.
     *
     * @return el texto para la segunda fila del encabezado
     */
    protected String generadoPor() {
        String fecha = LocalDateTime.now(ZONA).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String username = acceso.usuarioActual();
        Usuario u = username == null ? null : usuarioDao.findByUsername(username).orElse(null);
        String nombre = u != null ? u.getNombre() : (username != null ? username : "—");

        String alcance;
        if (acceso.esAdmin()) {
            alcance = "Todos los apiarios";
        } else if (u != null && u.getApiario() != null) {
            alcance = "Apiario " + u.getApiario().getNombre();
        } else {
            alcance = "Sin apiario asignado";
        }
        return "Generado el " + fecha + " por " + nombre + " · " + alcance;
    }

    /**
     * Une los criterios usados en "Filtros aplicados: a · b · c", o "Filtros
     * aplicados: ninguno" si la lista está vacía.
     *
     * @param criterios textos como "Apiario: La Esperanza"
     * @param sinFiltros texto a usar si no hay criterios
     * @return el texto para la tercera fila del encabezado
     */
    protected static String filtrosAplicados(List<String> criterios, String sinFiltros) {
        return criterios.isEmpty() ? sinFiltros : "Filtros aplicados: " + String.join(" · ", criterios);
    }

    /**
     * @param fecha una fecha
     * @return la fecha como dd/mm/yyyy
     */
    protected static String dia(LocalDate fecha) {
        return fecha.format(DIA);
    }
}
