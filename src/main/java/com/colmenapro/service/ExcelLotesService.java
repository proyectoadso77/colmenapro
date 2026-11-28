package com.colmenapro.service;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.colmenapro.domain.Cosecha;
import com.colmenapro.domain.Lote;
import com.colmenapro.service.ExcelPlantilla.Tono;

/**
 * Reporte de lotes en Excel (GET /lotes/excel). Qué lotes van lo decide quien
 * llama: el controlador usa loteService.listar(), que respeta el apiario del
 * usuario. El diseño de la hoja está en {@link ExcelPlantilla}.
 */
@Service
public class ExcelLotesService extends ExcelBase {

    private static final String[] TITULOS = { "Lote", "Fecha creación", "Cosecha", "Fecha cosecha", "Apiario",
            "Colmena", "Tipo de miel", "Kg cosecha", "Frascos", "Gramos por frasco", "Kg envasados", "Estado" };

    /** Ancho mínimo de cada columna, en caracteres. */
    private static final int[] ANCHOS = { 14, 14, 14, 14, 22, 11, 18, 12, 10, 12, 13, 14 };

    /**
     * @return el nombre del archivo: lotes_colmenapro_yyyy-MM-dd.xlsx
     */
    public String nombreArchivo() {
        return nombreArchivo("lotes");
    }

    /**
     * Escribe el libro de lotes con encabezado, tabla y totales de frascos y kg envasados.
     *
     * @param lotes  lotes a exportar
     * @param salida dónde escribir el archivo (por ejemplo, la respuesta HTTP)
     * @throws IOException si no se puede escribir el archivo
     */
    public void escribir(List<Lote> lotes, OutputStream salida) throws IOException {
        try (ExcelPlantilla x = new ExcelPlantilla("Lotes", TITULOS, ANCHOS)) {
            x.encabezado("ColmenaPro · Reporte de lotes de miel", generadoPor(), null);

            if (lotes.isEmpty()) {
                x.sinDatos("No hay lotes registrados");
            }
            for (Lote l : lotes) {
                Cosecha c = l.getCosecha();
                x.fila()
                        .texto(0, l.getCodigo())
                        .fecha(1, l.getFechaCreacion())
                        .texto(2, c.getCodigo())
                        .fecha(3, c.getFecha())
                        .texto(4, c.getApiario().getNombre())
                        .texto(5, c.getColmena().getCodigo())
                        .texto(6, c.getTipoMiel())
                        .decimal(7, c.getPesoKg())
                        .entero(8, l.getFrascos())
                        .entero(9, l.getGramosPorFrasco())
                        .decimal(10, kgEnvasados(l))
                        .etiqueta(11, l.getEstado(), "Disponible".equalsIgnoreCase(l.getEstado()) ? Tono.VERDE : Tono.MIEL);
            }

            x.total(8, "SUM", "#,##0");      // frascos
            x.total(10, "SUM", "#,##0.0");   // kg envasados
            x.escribir(salida);
        }
    }

    private static BigDecimal kgEnvasados(Lote l) {
        if (l.getFrascos() == null || l.getGramosPorFrasco() == null) {
            return null;
        }
        return BigDecimal.valueOf((long) l.getFrascos() * l.getGramosPorFrasco()).divide(BigDecimal.valueOf(1000));
    }
}
