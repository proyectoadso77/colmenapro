package com.colmenapro.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.ApiarioDao;
import com.colmenapro.dao.PerfilDao;
import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Perfil;
import com.colmenapro.domain.Usuario;
import com.colmenapro.dto.RegistroForm;
import com.colmenapro.dto.UsuarioForm;

/**
 * Implementación de {@link IUsuarioService}. Además de la regla de seguridad
 * en SecurityConfig (/usuarios/** solo para ADMIN), cada método vuelve a
 * revisar que quien llama sea ADMIN.
 */
@Service
public class UsuarioService implements IUsuarioService {

    /** Nombre del perfil administrador en la tabla perfil. */
    public static final String ADMIN = "ADMIN";

    /** Nombre del perfil que reciben los usuarios que se registran solos. */
    public static final String APICULTOR = "APICULTOR";

    private static final int MINIMO_CLAVE = 8;

    @Autowired
    private UsuarioDao usuarioDao;
    @Autowired
    private PerfilDao perfilDao;
    @Autowired
    private ApiarioDao apiarioDao;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private Acceso acceso;

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        exigirAdmin();
        return usuarioDao.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Perfil> listarPerfiles() {
        exigirAdmin();
        return perfilDao.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioForm formulario(Integer id) {
        exigirAdmin();
        Usuario u = usuarioDao.findById(id).orElse(null);
        if (u == null) {
            return null;
        }
        UsuarioForm f = new UsuarioForm();
        f.setId(u.getId());
        f.setNombre(u.getNombre());
        f.setUsername(u.getUsername());
        f.setPerfilId(u.getPerfil().getId());
        f.setApiarioId(u.getApiario() == null ? null : u.getApiario().getId());
        // La contraseña no se copia: el campo "clave" siempre llega vacío a la vista.
        return f;
    }

    @Override
    @Transactional
    public Usuario guardar(UsuarioForm f) {
        exigirAdmin();
        Usuario u = f.isNuevo() ? new Usuario()
                : usuarioDao.findById(f.getId()).orElseThrow(() -> new NegocioException("El usuario ya no existe."));
        boolean soyYo = !f.isNuevo() && u.getUsername().equals(acceso.usuarioActual());
        String username = f.getUsername().trim();

        // Usuario único (sin importar mayúsculas)
        usuarioDao.findByUsernameIgnoreCase(username)
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> {
                    throw new NegocioException("username", "Ya existe un usuario con ese nombre de usuario.");
                });
        if (soyYo && !username.equals(u.getUsername())) {
            throw new NegocioException("username",
                    "No puedes cambiar tu propio usuario mientras tienes la sesión abierta.");
        }

        // Perfil y apiario
        Perfil perfil = perfilDao.findById(f.getPerfilId())
                .orElseThrow(() -> new NegocioException("perfilId", "Elige un perfil válido."));
        boolean seraAdmin = ADMIN.equals(perfil.getNombre());
        Apiario apiario = null;
        if (!seraAdmin) {
            if (f.getApiarioId() == null) {
                throw new NegocioException("apiarioId", "Elige el apiario de este apicultor.");
            }
            apiario = apiarioDao.findById(f.getApiarioId())
                    .orElseThrow(() -> new NegocioException("apiarioId", "Elige un apiario válido."));
        }

        // Reglas para no quedarse sin administradores
        boolean eraAdminActivo = !f.isNuevo() && esAdmin(u) && Boolean.TRUE.equals(u.getActivo());
        if (eraAdminActivo && !seraAdmin) {
            if (soyYo) {
                throw new NegocioException("perfilId", "No puedes quitarte a ti mismo el perfil de administrador.");
            }
            if (usuarioDao.countByPerfilNombreAndActivoTrue(ADMIN) <= 1) {
                throw new NegocioException("perfilId", "Debe quedar al menos un administrador activo.");
            }
        }

        // Contraseña: obligatoria al crear; al editar, vacía = se conserva la actual
        String clave = f.getClave() == null ? "" : f.getClave();
        if (f.isNuevo() && clave.isEmpty()) {
            throw new NegocioException("clave", "Escribe una contraseña.");
        }
        if (!clave.isEmpty()) {
            if (clave.length() < MINIMO_CLAVE) {
                throw new NegocioException("clave", "La contraseña debe tener al menos " + MINIMO_CLAVE + " caracteres.");
            }
            u.setPassword(passwordEncoder.encode(clave));   // BCrypt: se guarda el hash, nunca el texto
        }

        u.setNombre(f.getNombre().trim());
        u.setUsername(username);
        u.setPerfil(perfil);
        u.setApiario(apiario);
        if (u.getActivo() == null) {
            u.setActivo(Boolean.TRUE);
        }
        return usuarioDao.save(u);
    }

    @Override
    @Transactional
    public Usuario cambiarEstado(Integer id) {
        exigirAdmin();
        Usuario u = usuarioDao.findById(id).orElseThrow(() -> new NegocioException("El usuario ya no existe."));
        boolean activo = Boolean.TRUE.equals(u.getActivo());
        if (activo) {
            if (u.getUsername().equals(acceso.usuarioActual())) {
                throw new NegocioException("No puedes desactivar tu propio usuario.");
            }
            if (esAdmin(u) && usuarioDao.countByPerfilNombreAndActivoTrue(ADMIN) <= 1) {
                throw new NegocioException("No puedes desactivar al último administrador activo.");
            }
        }
        u.setActivo(!activo);
        return usuarioDao.save(u);
    }

    @Override
    @Transactional
    public Usuario registrar(RegistroForm f) {
        // Público: no se llama a exigirAdmin()
        String username = f.getUsername().trim();
        if (usuarioDao.findByUsernameIgnoreCase(username).isPresent()) {
            throw new NegocioException("username", "Ese nombre de usuario ya existe. Elige otro.");
        }
        Perfil apicultor = perfilDao.findByNombre(APICULTOR)
                .orElseThrow(() -> new NegocioException("No se pudo completar el registro. Intenta más tarde."));
        Usuario u = new Usuario();
        u.setNombre(f.getNombre().trim());
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(f.getClave()));   // BCrypt
        u.setPerfil(apicultor);
        u.setApiario(null);            // el administrador se lo asigna al activarlo
        u.setActivo(Boolean.FALSE);    // no puede entrar hasta que el administrador lo active
        return usuarioDao.save(u);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean usuarioDisponible(String username) {
        // Público: no se llama a exigirAdmin()
        if (username == null || username.isBlank()) {
            return false;
        }
        return usuarioDao.findByUsernameIgnoreCase(username.trim()).isEmpty();
    }

    private static boolean esAdmin(Usuario u) {
        return u.getPerfil() != null && ADMIN.equals(u.getPerfil().getNombre());
    }

    private void exigirAdmin() {
        if (!acceso.esAdmin()) {
            throw new AccessDeniedException("Solo el administrador puede gestionar usuarios.");
        }
    }
}
