package com.colmenapro.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.colmenapro.dao.UsuarioDao;

@Component
public class Acceso {

    @Autowired
    private UsuarioDao usuarioDao;

    private Authentication sesion() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public boolean esAdmin() {
        Authentication a = sesion();
        return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    }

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

    public boolean puedeVer(Integer apiarioId) {
        if (esAdmin()) {
            return true;
        }
        return apiarioId != null && apiarioId.equals(apiarioAsignado());
    }

    public void exigir(Integer apiarioId) {
        if (!puedeVer(apiarioId)) {
            throw new AccessDeniedException("Este apiario no está asignado a tu usuario.");
        }
    }
}
