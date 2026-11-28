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
import com.colmenapro.domain.Cosecha;
import com.colmenapro.dto.FiltroCosecha;
import com.colmenapro.service.ExcelPlantilla.Tono;

/**
 * Reporte de cosechas en Excel (GET /cosechas/excel). Exporta exactamente lo que
 * muestra el filtro multicriterio de la página de cosechas: el controlador usa
 * cosechaService.filtrar(filtro), que respeta el apiario del usuario.
 */
@Service
public class ExcelCosechasService extends ExcelBase {

    private static final String[] TITULOS = { "Código", "Fecha", "Apiario", "Colmena", "Tipo de miel", "Kg",
            "Humedad (%)", "Lote", "Observaciones" };

    /** Ancho mínimo de cada columna, en caracteres. */
    private static final int[] ANCHOS = { 12, 13, 20, 11, 18, 10, 12, 14, 40 };

    private static final int COL_KG = 5;

    @Autowired
    private ApiarioDao apiarioDao;

    @Autowired
    private ColmenaDao colmenaDao;

    /**
     * @return el nombre del archivo: cosechas_colmenapro_yyyy-MM-dd.xlsx
     */
    public String nombreArchivo() {
        return nombreArchivo("cosechas");
    }

    /**
     * Escribe el libro de cosechas con los filtros aplicados y el total de kg.
     *
     * @param cosechas cosechas que cumplen el filtro
     * @param filtro   criterios usados, para la fila "Filtros aplicados"
     * @param salida   dónde escribir el archivo (por ejemplo, la respuesta HTTP)
     * @throws IOException si no se puede escribir el archivo
     */
    public void escribir(List<Cosecha> cosechas, FiltroCosecha filtro, OutputStream salida) throws IOException {
        try (ExcelPlantilla x = new ExcelPlantilla("Cosechas", TITULOS, ANCHOS)) {
            x.encabezado("ColmenaPro · Reporte de cosechas", generadoPor(), textoFiltros(filtro));

            if (cosechas.isEmpty()) {
                x.sinDatos(filtro.isActivo() ? "Ninguna cosecha cumple el filtro" : "No hay cosechas registradas");
            }
            for (Cosecha c : cosechas) {
                ExcelPlantilla.Fila f = x.fila()
                        .texto(0, c.getCodigo())
                        .fecha(1, c.getFecha())
                        .texto(2, c.getApiario().getNombre())
                        .texto(3, c.getColmena().getCodigo())
                        .texto(4, c.getTipoMiel())
                        .decimal(COL_KG, c.getPesoKg())
                        .decimal(6, c.getHumedad())
                        .textoLargo(8, c.getObservaciones());
                if (c.getLote() != null) {
                    f.etiqueta(7, c.getLote().getCodigo(), Tono.VERDE);
                } else {
                    f.etiqueta(7, "Sin lote", Tono.AMBAR);
                }
            }

            x.total(COL_KG, "SUM", "#,##0.0 \"kg\"");
            x.escribir(salida);
        }
    }

    /** "Filtros aplicados: Apiario: La Esperanza · Desde: 01/11/2026 ..." o "Sin filtros". */
    private String textoFiltros(FiltroCosecha f) {
        List<String> criterios = new ArrayList<>();
        if (f.getApiario() != null) {
            criterios.add("Apiario: " + apiarioDao.findById(f.getApiario()).filter(a -> acceso.puedeVer(a.getId())).map(Apiario::getNombre).orElse("—"));
        }
        if (f.getColmena() != null) {
            criterios.add("Colmena: " + colmenaDao.findById(f.getColmena()).filter(c -> acceso.puedeVer(c.getApiario().getId())).map(Colmena::getCodigo).orElse("—"));
        }
        if (f.getDesde() != null) {
            criterios.add("Desde: " + dia(f.getDesde()));
        }
        if (f.getHasta() != null) {
            criterios.add("Hasta: " + dia(f.getHasta()));
        }
        if (f.getTipoMiel() != null && !f.getTipoMiel().isBlank()) {
            criterios.add("Tipo de miel: " + f.getTipoMiel());
        }
        if (f.getSinLote() != null) {
            criterios.add(f.getSinLote() ? "Solo sin lote" : "Solo con lote");
        }
        return filtrosAplicados(criterios, "Sin filtros: todas las cosechas");
    }
}
