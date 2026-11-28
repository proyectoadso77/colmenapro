package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Usuario;
import com.colmenapro.service.Acceso;
import com.colmenapro.service.IApiarioService;

/**
 * Agrega a todas las páginas los datos de la sesión: nombre del usuario, si es
 * administrador (para mostrar u ocultar opciones del menú), su rol y la lista de
 * apiarios que puede ver.
 */
@ControllerAdvice
public class AtributosGlobales {

    @Autowired
    private IApiarioService apiarioService;
    @Autowired
    private UsuarioDao usuarioDao;
    @Autowired
    private Acceso acceso;

    /**
     * Se ejecuta antes de cada controlador. Sin sesión (páginas públicas) no agrega nada.
     *
     * @param model          modelo de la vista
     * @param authentication sesión actual, o null si nadie inició sesión
     */
    @ModelAttribute
    public void datosDeSesion(Model model, Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            return;
        }
        boolean esAdmin = acceso.esAdmin();
        Usuario u = usuarioDao.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("esAdmin", esAdmin);
        model.addAttribute("usuario", u != null ? u.getNombre() : authentication.getName());
        model.addAttribute("rolTexto", esAdmin ? "Administrador"
                : (u != null && u.getApiario() != null ? "Apicultor · " + u.getApiario().getNombre() : "Apicultor"));
        model.addAttribute("listaApiarios", apiarioService.listar());
    }
}
