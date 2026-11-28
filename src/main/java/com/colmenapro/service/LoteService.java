package com.colmenapro.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.CosechaDao;
import com.colmenapro.dao.LoteDao;
import com.colmenapro.domain.Cosecha;
import com.colmenapro.domain.Lote;

/**
 * Implementación de {@link ILoteService}. Crea los lotes a partir de una cosecha
 * y les asigna el código que va en el QR (por ejemplo M-2026-024).
 */
@Service
public class LoteService implements ILoteService {

    @Autowired
    private LoteDao loteDao;

    @Autowired
    private CosechaDao cosechaDao;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Lote> listar() {
        List<Lote> todos = loteDao.findAllByOrderByFechaCreacionDescIdDesc();
        if (acceso.esAdmin()) {
            return todos;
        }
        Integer mio = acceso.apiarioAsignado();
        return todos.stream().filter(l -> l.getCosecha().getApiario().getId().equals(mio)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Lote buscar(Integer id) {
        Lote lote = loteDao.findById(id).orElse(null);
        if (lote != null) {
            acceso.exigir(lote.getCosecha().getApiario().getId());
        }
        return lote;
    }

    @Override
    @Transactional(readOnly = true)
    public Lote buscarPorCodigo(String codigo) {
        return loteDao.findByCodigo(codigo).orElse(null);
    }

    @Override
    @Transactional
    public Lote crearDesdeCosecha(Integer cosechaId, Integer frascos, Integer gramosPorFrasco) {
        Cosecha cosecha = cosechaDao.findById(cosechaId)
                .orElseThrow(() -> new NegocioException("La cosecha no existe."));
        acceso.exigir(cosecha.getApiario().getId());
        if (loteDao.findByCosechaId(cosechaId).isPresent()) {
            throw new NegocioException("Esta cosecha ya tiene un lote.");
        }
        if (frascos == null || frascos < 1 || gramosPorFrasco == null || gramosPorFrasco < 1) {
            throw new NegocioException("Escribe cuántos frascos salieron y de cuántos gramos.");
        }
        BigDecimal gramosLote = BigDecimal.valueOf((long) frascos * gramosPorFrasco);
        BigDecimal gramosCosecha = cosecha.getPesoKg().multiply(BigDecimal.valueOf(1000));
        if (gramosLote.compareTo(gramosCosecha) > 0) {
            throw new NegocioException("Los frascos suman más miel que la cosecha: " + frascos + " × "
                    + gramosPorFrasco + " g es más que " + cosecha.getPesoKg().stripTrailingZeros().toPlainString()
                    + " kg.");
        }
        Lote lote = new Lote();
        lote.setCosecha(cosecha);
        lote.setCodigo(codigoDeLote(cosecha));
        lote.setFechaCreacion(LocalDate.now());
        lote.setFrascos(frascos);
        lote.setGramosPorFrasco(gramosPorFrasco);
        lote.setEstado("Disponible");
        return loteDao.save(lote);
    }

    private String codigoDeLote(Cosecha cosecha) {
        String numero = cosecha.getCodigo() != null && cosecha.getCodigo().startsWith("COS-")
                ? cosecha.getCodigo().substring(4)
                : String.format("%03d", cosecha.getId());
        return "M-" + cosecha.getFecha().getYear() + "-" + numero;
    }
}
