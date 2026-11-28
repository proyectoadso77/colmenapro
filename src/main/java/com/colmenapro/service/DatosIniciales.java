package com.colmenapro.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ApiarioDao;
import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.CosechaDao;
import com.colmenapro.dao.LoteDao;
import com.colmenapro.dao.RevisionDao;
import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Cosecha;
import com.colmenapro.domain.Lote;
import com.colmenapro.domain.Revision;

/**
 * Al arrancar, si la base de datos no tiene apiarios, crea datos de ejemplo
 * (apiarios, colmenas, revisiones, cosechas y lotes) para poder probar el sistema.
 * Si ya hay apiarios no hace nada, así nunca borra ni duplica datos.
 */
@Component
@Order(1)
public class DatosIniciales implements CommandLineRunner {

    @Autowired
    private ApiarioDao apiarioDao;
    @Autowired
    private ColmenaDao colmenaDao;
    @Autowired
    private RevisionDao revisionDao;
    @Autowired
    private CosechaDao cosechaDao;
    @Autowired
    private LoteDao loteDao;

    /**
     * Crea los datos de ejemplo solo si no hay apiarios.
     *
     * @param args argumentos de arranque (no se usan)
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (apiarioDao.count() > 0) {
            return;
        }
        LocalDate hoy = LocalDate.now();

        Apiario esperanza = apiario("La Esperanza", "Rionegro", "Vereda El Tablazo", 2125, "Multifloral andina",
                LocalDate.of(2024, 2, 12));
        Apiario porvenir = apiario("El Porvenir", "La Ceja", "Vereda San José", 2200, "Multifloral",
                LocalDate.of(2024, 6, 3));

        Colmena c08 = null;
        Colmena c02 = null;
        Colmena c04 = null;
        for (int i = 1; i <= 18; i++) {
            String codigo = String.format("C-%02d", i);
            String estado = "SANA";
            LocalDate revisada = hoy.minusDays(2 + i % 5);
            String plagas = null;
            if (i == 3 || i == 10 || i == 14) {
                estado = "REVISAR";
            }
            if (i == 7) {
                estado = "RIESGO";
                plagas = "Posible varroa";
            }
            if (i == 15 || i == 18) {
                revisada = hoy.minusDays(21);
            }
            Colmena c = colmena(esperanza, codigo, estado, revisada, plagas, 2025);
            if (i == 8) {
                c08 = c;
            }
            if (i == 2) {
                c02 = c;
            }
            if (i == 4) {
                c04 = c;
            }
        }

        for (int i = 1; i <= 12; i++) {
            colmena(porvenir, String.format("P-%02d", i), i <= 2 ? "REVISAR" : "SANA", hoy.minusDays(3 + i % 4), null,
                    2025);
        }

        revision(c08, hoy.minusDays(3), "SANA", true, null, null, "Reina presente. Cría uniforme. Reservas suficientes.");
        revision(c08, hoy.minusDays(17), "SANA", true, null, null, "Sin presencia de plagas. Se agregó un alza.");
        revision(c08, hoy.minusDays(31), "REVISAR", true, null, "Alimentación de apoyo",
                "Reservas bajas. Alimentación de apoyo aplicada.");

        Cosecha cos22 = cosecha("COS-022", c04, hoy.minusDays(19), "105", "17.6");
        Cosecha cos23 = cosecha("COS-023", c02, hoy.minusDays(10), "170", "17.9");
        cosecha("COS-024", c08, hoy.minusDays(1), "18", "17.8");
        lote(cos22, "M-" + cos22.getFecha().getYear() + "-022", 210, 500);
        lote(cos23, "M-" + cos23.getFecha().getYear() + "-023", 340, 500);
    }

    private Apiario apiario(String nombre, String municipio, String vereda, int altitud, String floracion,
            LocalDate creado) {
        Apiario a = new Apiario();
        a.setNombre(nombre);
        a.setMunicipio(municipio);
        a.setDepartamento("Antioquia");
        a.setVereda(vereda);
        a.setAltitud(altitud);
        a.setFloracion(floracion);
        a.setResponsable("Ana María López");
        a.setFechaCreacion(creado);
        return apiarioDao.save(a);
    }

    private Colmena colmena(Apiario apiario, String codigo, String estado, LocalDate revisada, String plagas,
            int anioReina) {
        Colmena c = new Colmena();
        c.setApiario(apiario);
        c.setCodigo(codigo);
        c.setEstado(estado);
        c.setUltimaRevision(revisada);
        c.setPlagas(plagas);
        c.setReinaAnio(anioReina);
        c.setFechaInstalacion(apiario.getFechaCreacion());
        return colmenaDao.save(c);
    }

    private void revision(Colmena colmena, LocalDate fecha, String estado, boolean reina, String plagas,
            String tratamiento, String notas) {
        Revision r = new Revision();
        r.setColmena(colmena);
        r.setFecha(fecha);
        r.setEstado(estado);
        r.setReinaPresente(reina);
        r.setPlagas(plagas);
        r.setTratamiento(tratamiento);
        r.setNotas(notas);
        revisionDao.save(r);
    }

    private Cosecha cosecha(String codigo, Colmena colmena, LocalDate fecha, String kg, String humedad) {
        Cosecha c = new Cosecha();
        c.setCodigo(codigo);
        c.setColmena(colmena);
        c.setApiario(colmena.getApiario());
        c.setFecha(fecha);
        c.setPesoKg(new BigDecimal(kg));
        c.setHumedad(new BigDecimal(humedad));
        c.setTipoMiel("Multifloral");
        return cosechaDao.save(c);
    }

    private void lote(Cosecha cosecha, String codigo, int frascos, int gramos) {
        Lote l = new Lote();
        l.setCosecha(cosecha);
        l.setCodigo(codigo);
        l.setFechaCreacion(cosecha.getFecha());
        l.setFrascos(frascos);
        l.setGramosPorFrasco(gramos);
        loteDao.save(l);
    }
}
