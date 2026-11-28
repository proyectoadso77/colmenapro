package com.colmenapro.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.CosechaDao;
import com.colmenapro.dao.RevisionDao;
import com.colmenapro.domain.Colmena;

/**
 * Implementación de {@link IColmenaService}. Revisa el permiso por apiario en cada
 * operación y no deja eliminar colmenas con revisiones o cosechas.
 */
@Service
public class ColmenaService implements IColmenaService {

    @Autowired
    private ColmenaDao colmenaDao;

    @Autowired
    private RevisionDao revisionDao;

    @Autowired
    private CosechaDao cosechaDao;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Colmena> listarTodas() {
        if (acceso.esAdmin()) {
            return colmenaDao.findAllByOrderByCodigoAsc();
        }
        return colmenaDao.findByApiarioIdOrderByCodigoAsc(acceso.apiarioAsignado());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Colmena> listarPorApiario(Integer apiarioId) {
        acceso.exigir(apiarioId);
        return colmenaDao.findByApiarioIdOrderByCodigoAsc(apiarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public Colmena buscar(Integer id) {
        Colmena colmena = colmenaDao.findById(id).orElse(null);
        if (colmena != null) {
            acceso.exigir(colmena.getApiario().getId());
        }
        return colmena;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeCodigo(Integer apiarioId, String codigo, Integer idActual) {
        Optional<Colmena> otra = colmenaDao.findByApiarioIdAndCodigo(apiarioId, codigo);
        return otra.isPresent() && !otra.get().getId().equals(idActual);
    }

    @Override
    @Transactional
    public void guardar(Colmena colmena) {
        acceso.exigir(colmena.getApiario().getId());
        if (colmena.getId() == null) {
            // Colmena nueva: el estado lo pone el sistema, no el formulario.
            colmena.setEstado("SANA");
            colmena.setUltimaRevision(null);
            colmena.setReinaPresente(Boolean.TRUE);
            colmena.setPlagas(null);
            colmenaDao.save(colmena);
            return;
        }
        // Edición: se carga la colmena de la base de datos y solo se copian los
        // campos que el formulario puede cambiar. El estado, la reina y las plagas
        // solo cambian al registrar una revisión (RevisionService).
        Colmena actual = colmenaDao.findById(colmena.getId())
                .orElseThrow(() -> new NegocioException("La colmena ya no existe."));
        acceso.exigir(actual.getApiario().getId());
        actual.setApiario(colmena.getApiario());
        actual.setCodigo(colmena.getCodigo());
        actual.setTipo(colmena.getTipo());
        actual.setCuadros(colmena.getCuadros());
        actual.setFechaInstalacion(colmena.getFechaInstalacion());
        actual.setReinaAnio(colmena.getReinaAnio());
        colmenaDao.save(actual);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Colmena colmena = colmenaDao.findById(id).orElseThrow(() -> new NegocioException("La colmena ya no existe."));
        acceso.exigir(colmena.getApiario().getId());
        if (revisionDao.countByColmenaId(id) > 0 || cosechaDao.countByColmenaId(id) > 0) {
            throw new NegocioException("No se puede eliminar la colmena porque ya tiene revisiones o cosechas registradas.");
        }
        colmenaDao.deleteById(id);
    }
}
