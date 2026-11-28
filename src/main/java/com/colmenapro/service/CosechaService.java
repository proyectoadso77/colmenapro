package com.colmenapro.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.CosechaDao;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Cosecha;
import com.colmenapro.dto.FiltroCosecha;

/**
 * Implementación de {@link ICosechaService}. Incluye el filtro multicriterio que
 * usan la página de cosechas y el reporte en Excel.
 */
@Service
public class CosechaService implements ICosechaService {

    @Autowired
    private CosechaDao cosechaDao;

    @Autowired
    private ColmenaDao colmenaDao;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Cosecha> listar() {
        List<Cosecha> todas = cosechaDao.findAllByOrderByFechaDescIdDesc();
        if (acceso.esAdmin()) {
            return todas;
        }
        Integer mio = acceso.apiarioAsignado();
        return todas.stream().filter(c -> c.getApiario().getId().equals(mio)).toList();
    }

    /**
     * Filtro multicriterio: parte de las cosechas que el usuario puede ver
     * (listar() ya aplica el permiso por apiario) y aplica, uno tras otro, solo
     * los criterios que vienen llenos. Si un criterio está vacío no filtra.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Cosecha> filtrar(FiltroCosecha f) {
        return listar().stream()
                .filter(c -> f.getApiario() == null || c.getApiario().getId().equals(f.getApiario()))
                .filter(c -> f.getColmena() == null || c.getColmena().getId().equals(f.getColmena()))
                .filter(c -> f.getDesde() == null || !c.getFecha().isBefore(f.getDesde()))
                .filter(c -> f.getHasta() == null || !c.getFecha().isAfter(f.getHasta()))
                .filter(c -> f.getTipoMiel() == null || f.getTipoMiel().isBlank()
                        || f.getTipoMiel().equalsIgnoreCase(c.getTipoMiel()))
                .filter(c -> f.getSinLote() == null || f.getSinLote() == (c.getLote() == null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cosecha> listarPorColmena(Integer colmenaId) {
        colmenaDao.findById(colmenaId).ifPresent(c -> acceso.exigir(c.getApiario().getId()));
        return cosechaDao.findByColmenaIdOrderByFechaDescIdDesc(colmenaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cosecha> listarSinLote() {
        return cosechaDao.findSinLote().stream()
                .filter(c -> acceso.puedeVer(c.getApiario().getId())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Cosecha buscar(Integer id) {
        Cosecha cosecha = cosechaDao.findById(id).orElse(null);
        if (cosecha != null) {
            acceso.exigir(cosecha.getApiario().getId());
        }
        return cosecha;
    }

    @Override
    @Transactional
    public void guardar(Cosecha cosecha) {
        Colmena colmena = colmenaDao.findById(cosecha.getColmena().getId())
                .orElseThrow(() -> new NegocioException("La colmena ya no existe."));
        acceso.exigir(colmena.getApiario().getId());
        cosecha.setId(null);
        cosecha.setColmena(colmena);
        cosecha.setApiario(colmena.getApiario());
        if (cosecha.getCodigo() == null) {
            cosecha.setCodigo(siguienteCodigo());
        }
        cosechaDao.save(cosecha);
    }

    private String siguienteCodigo() {
        int mayor = 0;
        for (String codigo : cosechaDao.codigosCOS()) {
            try {
                mayor = Math.max(mayor, Integer.parseInt(codigo.substring(4)));
            } catch (NumberFormatException e) {
                // Código con otro formato: se ignora.
            }
        }
        return String.format("COS-%03d", mayor + 1);
    }
}
