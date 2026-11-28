package com.colmenapro.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.RevisionDao;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Revision;
import com.colmenapro.dto.FiltroRevision;

/**
 * Implementación de {@link IRevisionService}. Al registrar una revisión actualiza
 * el estado de la colmena, que es lo que pinta el color de cada hexágono del panal.
 */
@Service
public class RevisionService implements IRevisionService {

    @Autowired
    private RevisionDao revisionDao;

    @Autowired
    private ColmenaDao colmenaDao;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Revision> listarRecientes() {
        if (acceso.esAdmin()) {
            return revisionDao.findTop30ByOrderByFechaDescIdDesc();
        }
        return revisionDao.findTop30ByColmenaApiarioIdOrderByFechaDescIdDesc(acceso.apiarioAsignado());
    }

    /**
     * Filtro multicriterio. Sin criterios muestra las últimas 30 revisiones.
     * Con criterios busca en todas las revisiones que el usuario puede ver
     * (todas si es administrador, solo las de su apiario si es apicultor) y
     * aplica solo los criterios que vienen llenos.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Revision> filtrar(FiltroRevision f) {
        if (!f.isActivo()) {
            return listarRecientes();
        }
        List<Revision> base = acceso.esAdmin()
                ? revisionDao.findAllByOrderByFechaDescIdDesc()
                : revisionDao.findByColmenaApiarioIdOrderByFechaDescIdDesc(acceso.apiarioAsignado());
        return base.stream()
                .filter(r -> f.getApiario() == null || r.getColmena().getApiario().getId().equals(f.getApiario()))
                .filter(r -> f.getColmena() == null || r.getColmena().getId().equals(f.getColmena()))
                .filter(r -> f.getEstado() == null || f.getEstado().isBlank() || f.getEstado().equals(r.getEstado()))
                .filter(r -> f.getDesde() == null || !r.getFecha().isBefore(f.getDesde()))
                .filter(r -> f.getHasta() == null || !r.getFecha().isAfter(f.getHasta()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Revision> listarPorColmena(Integer colmenaId) {
        colmenaDao.findById(colmenaId).ifPresent(c -> acceso.exigir(c.getApiario().getId()));
        return revisionDao.findByColmenaIdOrderByFechaDescIdDesc(colmenaId);
    }

    @Override
    @Transactional
    public void registrar(Revision revision) {
        Colmena colmena = colmenaDao.findById(revision.getColmena().getId())
                .orElseThrow(() -> new NegocioException("La colmena ya no existe."));
        acceso.exigir(colmena.getApiario().getId());
        revision.setId(null);
        revision.setColmena(colmena);
        revisionDao.save(revision);

        if (colmena.getUltimaRevision() == null || !revision.getFecha().isBefore(colmena.getUltimaRevision())) {
            colmena.setUltimaRevision(revision.getFecha());
            colmena.setEstado(revision.getEstado());
            colmena.setReinaPresente(revision.getReinaPresente());
            colmena.setPlagas(revision.getPlagas());
            colmenaDao.save(colmena);
        }
    }
}
