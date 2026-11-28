package com.colmenapro.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.CosechaDao;
import com.colmenapro.dao.RevisionDao;
import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Cosecha;
import com.colmenapro.domain.Revision;

/**
 * Implementación de {@link IResumenService}. Calcula los números del panel y de
 * la página de apiarios a partir de colmenas, revisiones y cosechas.
 */
@Service
public class ResumenService implements IResumenService {

    private static final int COLUMNAS = 6;

    @Autowired
    private IApiarioService apiarioService;
    @Autowired
    private Acceso acceso;

    @Autowired
    private ColmenaDao colmenaDao;

    @Autowired
    private CosechaDao cosechaDao;

    @Autowired
    private RevisionDao revisionDao;

    @Override
    @Transactional(readOnly = true)
    public ResumenPanel panel(Integer apiarioId, Integer colmenaId) {
        List<Apiario> apiarios = apiarioService.listar();
        if (apiarios.isEmpty()) {
            return ResumenPanel.vacio();
        }
        Apiario apiario = apiarios.get(0);
        if (apiarioId != null) {
            for (Apiario a : apiarios) {
                if (a.getId().equals(apiarioId)) {
                    apiario = a;
                }
            }
        }

        List<Colmena> colmenas = colmenaDao.findByApiarioIdOrderByCodigoAsc(apiario.getId());
        int sanas = contar(colmenas, "SANA");
        int revisar = contar(colmenas, "REVISAR");
        int riesgo = contar(colmenas, "RIESGO");
        int sinRevisar = contar(colmenas, "SIN_REVISAR");
        int porcentaje = colmenas.isEmpty() ? 0 : Math.round(sanas * 100f / colmenas.size());

        LocalDate desde = LocalDate.now().minusDays(30);
        BigDecimal kilos30 = cosechaDao.kilosDesdeApiario(apiario.getId(), desde);

        Colmena seleccionada = colmenas.isEmpty() ? null : colmenas.get(0);
        if (colmenaId != null) {
            for (Colmena c : colmenas) {
                if (c.getId().equals(colmenaId)) {
                    seleccionada = c;
                }
            }
        }
        BigDecimal kilosSel = seleccionada == null ? BigDecimal.ZERO
                : cosechaDao.kilosDesdeColmena(seleccionada.getId(), desde);

        return new ResumenPanel(apiario, partir(colmenas), colmenas.size(), sanas, revisar, riesgo, sinRevisar,
                porcentaje, kilos30, seleccionada, kilosSel, barras(apiario.getId()), pendientes(colmenas));
    }

    @Override
    @Transactional(readOnly = true)
    public ListadoApiarios apiarios() {
        List<ListadoApiarios.Tarjeta> tarjetas = new ArrayList<>();
        int totalColmenas = 0;
        BigDecimal kilosTotal = BigDecimal.ZERO;
        LocalDate desde = LocalDate.now().minusDays(30);
        for (Apiario a : apiarioService.listar()) {
            List<Colmena> colmenas = colmenaDao.findByApiarioIdOrderByCodigoAsc(a.getId());
            BigDecimal kilos = cosechaDao.kilosDesdeApiario(a.getId(), desde);
            int atencion = contar(colmenas, "REVISAR") + contar(colmenas, "RIESGO");
            tarjetas.add(new ListadoApiarios.Tarjeta(a, colmenas.size(), contar(colmenas, "SANA"), atencion,
                    contar(colmenas, "SIN_REVISAR"), kilos));
            totalColmenas += colmenas.size();
            kilosTotal = kilosTotal.add(kilos);
        }
        return new ListadoApiarios(tarjetas, totalColmenas, kilosTotal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Evento> actividad(Integer apiarioId) {
        acceso.exigir(apiarioId);
        List<Evento> eventos = new ArrayList<>();
        for (Cosecha c : cosechaDao.findTop10ByApiarioIdOrderByFechaDescIdDesc(apiarioId)) {
            String nota = c.getLote() == null ? "Lista para crear lote" : "Lote " + c.getLote().getCodigo();
            eventos.add(new Evento(c.getFecha(), "Cosecha " + c.getCodigo(),
                    c.getColmena().getCodigo() + " · " + c.getPesoKg().stripTrailingZeros().toPlainString() + " kg",
                    nota));
        }
        for (Revision r : revisionDao.findTop10ByColmenaApiarioIdOrderByFechaDescIdDesc(apiarioId)) {
            String reina = Boolean.TRUE.equals(r.getReinaPresente()) ? "reina presente" : "reina sin ver";
            String plagas = (r.getPlagas() == null || r.getPlagas().isBlank()) ? "Sin plagas" : r.getPlagas();
            eventos.add(new Evento(r.getFecha(), "Revisión de " + r.getColmena().getCodigo(),
                    r.getEstadoTexto() + " · " + reina, plagas));
        }
        eventos.sort(Comparator.comparing(Evento::fecha).reversed());
        return eventos.size() > 5 ? new ArrayList<>(eventos.subList(0, 5)) : eventos;
    }

    private int contar(List<Colmena> colmenas, String estadoVisual) {
        int n = 0;
        for (Colmena c : colmenas) {
            if (estadoVisual.equals(c.getEstadoVisual())) {
                n++;
            }
        }
        return n;
    }

    private List<List<Colmena>> partir(List<Colmena> colmenas) {
        List<List<Colmena>> filas = new ArrayList<>();
        for (int i = 0; i < colmenas.size(); i += COLUMNAS) {
            filas.add(new ArrayList<>(colmenas.subList(i, Math.min(i + COLUMNAS, colmenas.size()))));
        }
        return filas;
    }

    private List<Colmena> pendientes(List<Colmena> colmenas) {
        List<Colmena> lista = new ArrayList<>();
        for (String estado : new String[] { "RIESGO", "REVISAR", "SIN_REVISAR" }) {
            for (Colmena c : colmenas) {
                if (estado.equals(c.getEstadoVisual())) {
                    lista.add(c);
                }
            }
        }
        return lista.size() > 5 ? new ArrayList<>(lista.subList(0, 5)) : lista;
    }

    private List<ResumenPanel.BarraCosecha> barras(Integer apiarioId) {
        List<Cosecha> cosechas = new ArrayList<>(cosechaDao.findTop6ByApiarioIdOrderByFechaDescIdDesc(apiarioId));
        Collections.reverse(cosechas);
        BigDecimal maximo = BigDecimal.ONE;
        for (Cosecha c : cosechas) {
            if (c.getPesoKg().compareTo(maximo) > 0) {
                maximo = c.getPesoKg();
            }
        }
        List<ResumenPanel.BarraCosecha> barras = new ArrayList<>();
        for (Cosecha c : cosechas) {
            int pct = c.getPesoKg().multiply(BigDecimal.valueOf(100)).divide(maximo, 0, RoundingMode.HALF_UP)
                    .intValue();
            barras.add(new ResumenPanel.BarraCosecha(c.getCodigo(), c.getFecha(), c.getPesoKg(), Math.max(pct, 6)));
        }
        return barras;
    }
}
