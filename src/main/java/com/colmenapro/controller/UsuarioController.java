package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.colmenapro.domain.Usuario;
import com.colmenapro.dto.UsuarioForm;
import com.colmenapro.service.IApiarioService;
import com.colmenapro.service.IUsuarioService;
import com.colmenapro.service.NegocioException;

import jakarta.validation.Valid;

/**
 * Módulo de usuarios y perfiles (/usuarios). Solo lo usa el ADMIN: la ruta
 * está protegida en SecurityConfig y el servicio vuelve a revisarlo.
 * Los usuarios no se eliminan, solo se activan o desactivan.
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IApiarioService apiarioService;

    /**
     * Lista de usuarios con su perfil, apiario y estado.
     *
     * @param model          modelo de la vista
     * @param authentication sesión actual, para no mostrar "Desactivar" en el propio usuario
     * @return la vista usuarios.html
     */
    @GetMapping
    public String lista(Model model, Authentication authentication) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("yo", authentication.getName());
        model.addAttribute("activo", "usuarios");
        return "usuarios";
    }

    /**
     * Formulario vacío para crear un usuario.
     *
     * @param model modelo de la vista
     * @return la vista usuario-form.html
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return formulario(new UsuarioForm(), model);
    }

    /**
     * Formulario con los datos de un usuario (sin la contraseña).
     *
     * @param id    id del usuario
     * @param model modelo de la vista
     * @return la vista usuario-form.html, o la lista si el usuario no existe
     */
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        UsuarioForm form = usuarioService.formulario(id);
        if (form == null) {
            return "redirect:/usuarios";
        }
        return formulario(form, model);
    }

    /**
     * Guarda el usuario. Los errores de formato (@Valid) y los de las reglas
     * de negocio (NegocioException) se muestran junto al campo.
     *
     * @param form      datos del formulario
     * @param resultado errores de validación
     * @param model     modelo de la vista
     * @param aviso     mensaje para la siguiente página
     * @return la lista si se guardó, o el formulario con los errores
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult resultado, Model model,
            RedirectAttributes aviso) {
        if (resultado.hasErrors()) {
            return formulario(form, model);
        }
        try {
            Usuario u = usuarioService.guardar(form);
            aviso.addFlashAttribute("ok", (form.isNuevo() ? "Usuario creado: " : "Usuario actualizado: ") + u.getNombre() + ".");
            return "redirect:/usuarios";
        } catch (NegocioException e) {
            if (e.getCampo() != null) {
                resultado.rejectValue(e.getCampo(), "negocio", e.getMessage());
            } else {
                model.addAttribute("error", e.getMessage());
            }
            return formulario(form, model);
        }
    }

    /**
     * Activa o desactiva un usuario (no se borra).
     *
     * @param id    id del usuario
     * @param aviso mensaje para la lista
     * @return redirección a la lista
     */
    @PostMapping("/estado/{id}")
    public String estado(@PathVariable Integer id, RedirectAttributes aviso) {
        try {
            Usuario u = usuarioService.cambiarEstado(id);
            aviso.addFlashAttribute("ok", u.getNombre() + (Boolean.TRUE.equals(u.getActivo())
                    ? " quedó activo y ya puede iniciar sesión." : " quedó inactivo y ya no puede iniciar sesión."));
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    private String formulario(UsuarioForm form, Model model) {
        form.setClave(null);   // la contraseña nunca vuelve a la vista, ni siquiera tras un error
        model.addAttribute("form", form);
        model.addAttribute("perfiles", usuarioService.listarPerfiles());
        model.addAttribute("apiarios", apiarioService.listar());
        model.addAttribute("activo", "usuarios");
        return "usuario-form";
    }
}
