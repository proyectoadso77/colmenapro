package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.colmenapro.dto.RegistroForm;
import com.colmenapro.service.IUsuarioService;
import com.colmenapro.service.NegocioException;

import jakarta.validation.Valid;

/**
 * Registro público (/registro). La ruta es pública en SecurityConfig y el
 * formulario lleva el token CSRF (lo agrega th:action). La cuenta queda
 * inactiva hasta que el administrador la active desde /usuarios.
 */
@Controller
@RequestMapping("/registro")
public class RegistroController {

    @Autowired
    private IUsuarioService usuarioService;

    /**
     * Formulario de registro vacío.
     *
     * @param model modelo de la vista
     * @return la vista registro.html
     */
    @GetMapping
    public String formulario(Model model) {
        return vista(new RegistroForm(), model);
    }

    /**
     * Crea la cuenta. Si hay errores, vuelve al formulario con lo escrito
     * (menos las contraseñas) y el mensaje debajo de cada campo.
     *
     * @param form      datos del formulario
     * @param resultado errores de validación
     * @param model     modelo de la vista
     * @param aviso     mensaje para la página de login
     * @return redirección al login si se registró, o el formulario con los errores
     */
    @PostMapping
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form, BindingResult resultado, Model model,
            RedirectAttributes aviso) {
        if (!resultado.hasFieldErrors("confirmarClave") && form.getClave() != null
                && !form.getClave().equals(form.getConfirmarClave())) {
            resultado.rejectValue("confirmarClave", "distinta", "Las contraseñas no coinciden");
        }
        if (resultado.hasErrors()) {
            return vista(form, model);
        }
        try {
            usuarioService.registrar(form);
        } catch (NegocioException e) {
            if (e.getCampo() != null) {
                resultado.rejectValue(e.getCampo(), "negocio", e.getMessage());
            } else {
                model.addAttribute("error", e.getMessage());
            }
            return vista(form, model);
        }
        aviso.addFlashAttribute("registrado", "Registro exitoso. El administrador activará tu cuenta.");
        return "redirect:/login";
    }

    /**
     * Disponibilidad del usuario para la validación en vivo (js/registro.js).
     *
     * @param usuario nombre de usuario que se está escribiendo
     * @return true si está libre, false si ya existe
     */
    @GetMapping("/disponible")
    @ResponseBody
    public boolean disponible(@RequestParam(defaultValue = "") String usuario) {
        return usuarioService.usuarioDisponible(usuario);
    }

    private String vista(RegistroForm form, Model model) {
        form.setClave(null);            // las contraseñas nunca vuelven a la vista
        form.setConfirmarClave(null);
        model.addAttribute("form", form);
        return "registro";
    }
}
