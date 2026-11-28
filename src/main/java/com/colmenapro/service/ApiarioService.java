package com.colmenapro.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ApiarioDao;
import com.colmenapro.dao.ColmenaDao;
import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Apiario;

/**
 * Implementación de {@link IApiarioService} con Spring Data (ApiarioDao).
 * Patrón Facade: el controlador solo llama a este servicio, que reúne el acceso a
 * datos, los permisos ({@link Acceso}) y las reglas de negocio. Los métodos con
 * {@code @Transactional} se ejecutan a través de un Proxy que Spring crea alrededor del bean.
 */
@Service
public class ApiarioService implements IApiarioService {

    @Autowired
    private ApiarioDao apiarioDao;

    @Autowired
    private ColmenaDao colmenaDao;
    @Autowired
    private UsuarioDao usuarioDao;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Apiario> listar() {
        List<Apiario> todos = apiarioDao.findAllByOrderByNombreAsc();
        if (acceso.esAdmin()) {
            return todos;
        }
        Integer mio = acceso.apiarioAsignado();
        return todos.stream().filter(a -> a.getId().equals(mio)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Apiario buscar(Integer id) {
        Apiario apiario = apiarioDao.findById(id).orElse(null);
        if (apiario != null) {
            acceso.exigir(apiario.getId());
        }
        return apiario;
    }

    @Override
    @Transactional
    public void guardar(Apiario apiario) {
        if (apiario.getFechaCreacion() == null) {
            apiario.setFechaCreacion(LocalDate.now());
        }
        apiarioDao.save(apiario);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (colmenaDao.countByApiarioId(id) > 0) {
            throw new NegocioException("No se puede eliminar un apiario que todavía tiene colmenas.");
        }
        if (usuarioDao.countByApiarioId(id) > 0) {
            throw new NegocioException("No se puede eliminar un apiario que tiene usuarios asignados.");
        }
        apiarioDao.deleteById(id);
    }
}
