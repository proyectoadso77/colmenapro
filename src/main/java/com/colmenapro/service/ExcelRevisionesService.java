package com.colmenapro.service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.colmenapro.dao.ApiarioDao;
import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Revision;
import com.colmenapro.dto.FiltroRevision;
import com.colmenapro.service.ExcelPlantilla.Tono;

/**
 * Reporte de revisiones en Excel (GET /revisiones/excel). Exporta exactamente lo
 * que muestra el filtro multicriterio de la página de revisiones: el controlador
 * usa revisionService.filtrar(filtro), que respeta el apiario del usuario. Sin
 * filtros son las últimas 30 revisiones, igual que en la página.
 */
@Service
public class ExcelRevisionesService extends ExcelBase {

    private static final String[] TITULOS = { "Fecha", "Apiario", "Colmena", "Estado", "Reina presente", "Plagas",
            "Tratamiento", "Notas" };

    /** Ancho mínimo de cada columna, en caracteres. */
    private static final int[] ANCHOS = { 13, 20, 11, 13, 10, 20, 20, 45 };

    @Autowired
    private ApiarioDao apiarioDao;

    @Autowired
    private ColmenaDao colmenaDao;

    /**
     * @return el nombre del archivo: revisiones_colmenapro_yyyy-MM-dd.xlsx
     */
    public String nombreArchivo() {
        return nombreArchivo("revisiones");
    }

    /**
     * Escribe el libro de revisiones con los filtros aplicados y la cantidad de revisiones.
     *
     * @param revisiones revisiones que cumplen el filtro
     * @param filtro     criterios usados, para la fila "Filtros aplicados"
     * @param salida     dónde escribir el archivo (por ejemplo, la respuesta HTTP)
     * @throws IOException si no se puede escribir el archivo
     */
    public void escribir(List<Revision> revisiones, FiltroRevision filtro, OutputStream salida) throws IOException {
        try (ExcelPlantilla x = new ExcelPlantilla("Revisiones", TITULOS, ANCHOS)) {
            x.encabezado("ColmenaPro · Reporte de revisiones", generadoPor(), textoFiltros(filtro));

            if (revisiones.isEmpty()) {
                x.sinDatos(filtro.isActivo() ? "Ninguna revisión cumple el filtro" : "No hay revisiones registradas");
            }
            for (Revision r : revisiones) {
                x.fila()
                        .fecha(0, r.getFecha())
                        .texto(1, r.getColmena().getApiario().getNombre())
                        .texto(2, r.getColmena().getCodigo())
                        .etiqueta(3, r.getEstadoTexto(), tono(r.getEstado()))
                        .texto(4, r.getReinaPresente() == null ? "" : (r.getReinaPresente() ? "Sí" : "No"))
                        .texto(5, r.getPlagas())
                        .texto(6, r.getTratamiento())
                        .textoLargo(7, r.getNotas());
            }

            // Cantidad de revisiones: COUNT cuenta las fechas (números) de la columna A.
            // El formato con [=1] escribe "1 revisión" y, para cualquier otro número, "N revisiones".
            x.total(0, "COUNT", "[=1]0 \"revisión\";0 \"revisiones\"");
            x.escribir(salida);
        }
    }

    private static Tono tono(String estado) {
        if ("SANA".equals(estado)) {
            return Tono.VERDE;
        }
        if ("RIESGO".equals(estado)) {
            return Tono.ROJO;
        }
        return "REVISAR".equals(estado) ? Tono.AMBAR : Tono.GRIS;
    }

    /** "Filtros aplicados: ..." o "Sin filtros: últimas 30 revisiones". */
    private String textoFiltros(FiltroRevision f) {
        List<String> criterios = new ArrayList<>();
        if (f.getApiario() != null) {
            criterios.add("Apiario: " + apiarioDao.findById(f.getApiario()).filter(a -> acceso.puedeVer(a.getId())).map(Apiario::getNombre).orElse("—"));
        }
        if (f.getColmena() != null) {
            criterios.add("Colmena: " + colmenaDao.findById(f.getColmena()).filter(c -> acceso.puedeVer(c.getApiario().getId())).map(Colmena::getCodigo).orElse("—"));
        }
        if (f.getEstado() != null && !f.getEstado().isBlank()) {
            criterios.add("Estado: " + switch (f.getEstado()) {
                case "SANA" -> "Sana";
                case "REVISAR" -> "Revisar";
                case "RIESGO" -> "En riesgo";
                default -> f.getEstado();
            });
        }
        if (f.getDesde() != null) {
            criterios.add("Desde: " + dia(f.getDesde()));
        }
        if (f.getHasta() != null) {
            criterios.add("Hasta: " + dia(f.getHasta()));
        }
        return filtrosAplicados(criterios, "Sin filtros: últimas 30 revisiones");
    }
}
