package com.colmenapro.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ApiarioDao;
import com.colmenapro.dao.PerfilDao;
import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Perfil;
import com.colmenapro.domain.Usuario;

/**
 * Al arrancar crea los perfiles (ADMIN y APICULTOR) y los usuarios de prueba
 * si todavía no existen. Las claves se guardan cifradas con BCrypt.
 */
@Component
@Order(2)
public class UsuariosIniciales implements CommandLineRunner {

    @Autowired
    private ApiarioDao apiarioDao;
    @Autowired
    private UsuarioDao usuarioDao;
    @Autowired
    private PerfilDao perfilDao;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Crea los perfiles y los usuarios de prueba que falten.
     *
     * @param args argumentos de arranque (no se usan)
     */
    @Override
    @Transactional
    public void run(String... args) {
        Perfil admin = perfil("ADMIN", "Administrador: ve y maneja todos los apiarios");
        Perfil apicultor = perfil("APICULTOR", "Apicultor: solo ve y maneja su apiario");

        Apiario jabura = buscar("Jabura");
        if (jabura == null) {
            jabura = new Apiario();
            jabura.setNombre("Jabura");
            jabura.setMunicipio("Puerto Gaitán");
            jabura.setDepartamento("Meta");
            jabura.setResponsable("Equipo Jabura");
            jabura.setFechaCreacion(LocalDate.now());
            jabura = apiarioDao.save(jabura);
        }

        usuario("admin", "12345", "Administrador", admin, null);
        usuario("jabura", "Jabura2026*", "Jabura", apicultor, jabura);
        usuario("esperanza", "esperanza123", "Ana María López", apicultor, buscar("La Esperanza"));
        usuario("porvenir", "porvenir123", "El Porvenir", apicultor, buscar("El Porvenir"));
    }

    private Perfil perfil(String nombre, String descripcion) {
        return perfilDao.findByNombre(nombre).orElseGet(() -> {
            Perfil p = new Perfil();
            p.setNombre(nombre);
            p.setDescripcion(descripcion);
            return perfilDao.save(p);
        });
    }

    private Apiario buscar(String nombre) {
        return apiarioDao.findAllByOrderByNombreAsc().stream()
                .filter(a -> nombre.equals(a.getNombre())).findFirst().orElse(null);
    }

    private void usuario(String username, String clave, String nombre, Perfil perfil, Apiario apiario) {
        if (usuarioDao.findByUsername(username).isPresent()) {
            return;
        }
        if (!"ADMIN".equals(perfil.getNombre()) && apiario == null) {
            return;
        }
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(clave));
        u.setNombre(nombre);
        u.setPerfil(perfil);
        u.setApiario(apiario);
        usuarioDao.save(u);
    }
}
