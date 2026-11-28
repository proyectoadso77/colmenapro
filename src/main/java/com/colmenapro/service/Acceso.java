package com.colmenapro.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.colmenapro.dao.UsuarioDao;

/**
 * Revisa los permisos por apiario del usuario que tiene la sesión abierta.
 * El ADMIN puede ver todos los apiarios; el APICULTOR solo el que tiene asignado.
 * Los servicios lo usan antes de leer o cambiar datos de un apiario.
 */
@Component
public class Acceso {

    @Autowired
    private UsuarioDao usuarioDao;

    private Authentication sesion() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * @return el nombre de usuario (username) de la sesión actual, o null si no hay sesión
     */
    public String usuarioActual() {
        Authentication a = sesion();
        return a == null ? null : a.getName();
    }

    /**
     * @return true si el usuario de la sesión tiene el perfil ADMIN
     */
    public boolean esAdmin() {
        Authentication a = sesion();
        return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Apiario del apicultor de la sesión.
     *
     * @return null si es ADMIN (ve todos); el id de su apiario si es APICULTOR;
     * -1 si es apicultor sin apiario (así no ve ninguno)
     */
    public Integer apiarioAsignado() {
        Authentication a = sesion();
        if (a == null || esAdmin()) {
            return null;
        }
        return usuarioDao.findByUsername(a.getName())
                .filter(u -> u.getApiario() != null)
                .map(u -> u.getApiario().getId())
                .orElse(-1);
    }

    /**
     * @param apiarioId id del apiario
     * @return true si el usuario de la sesión puede ver ese apiario
     */
    public boolean puedeVer(Integer apiarioId) {
        if (esAdmin()) {
            return true;
        }
        return apiarioId != null && apiarioId.equals(apiarioAsignado());
    }

    /**
     * Detiene la operación si el usuario no puede ver el apiario.
     *
     * @param apiarioId id del apiario
     * @throws org.springframework.security.access.AccessDeniedException si el apiario no es del usuario (Spring muestra error/403.html)
     */
    public void exigir(Integer apiarioId) {
        if (!puedeVer(apiarioId)) {
            throw new AccessDeniedException("Este apiario no está asignado a tu usuario.");
        }
    }
}
