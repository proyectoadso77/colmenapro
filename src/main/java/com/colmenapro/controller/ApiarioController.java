package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.colmenapro.domain.Apiario;
import com.colmenapro.service.IApiarioService;
import com.colmenapro.service.IResumenService;
import com.colmenapro.service.NegocioException;

import jakarta.validation.Valid;

/**
 * Páginas de apiarios (/apiarios): lista, ficha, crear, editar y eliminar.
 * Crear, editar y eliminar son solo para ADMIN (ver SecurityConfig).
 * Patrón MVC: el controlador recibe la petición, pide los datos al servicio (Modelo)
 * y elige la plantilla Thymeleaf (Vista).
 */
@Controller
@RequestMapping("/apiarios")
public class ApiarioController {

    @Autowired
    private IApiarioService apiarioService;

    @Autowired
    private IResumenService resumenService;

    /**
     * Lista de apiarios con sus totales.
     *
     * @param model modelo de la vista
     * @return la vista apiarios.html
     */
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("l", resumenService.apiarios());
        model.addAttribute("activo", "apiarios");
        return "apiarios";
    }

    /**
     * Ficha de un apiario: panal, datos y actividad reciente.
     *
     * @param id    id del apiario
     * @param model modelo de la vista
     * @return la vista apiario-detalle.html, o la lista si el apiario no existe
     */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Apiario apiario = apiarioService.buscar(id);
        if (apiario == null) {
            return "redirect:/apiarios";
        }
        model.addAttribute("apiario", apiario);
        model.addAttribute("r", resumenService.panel(id, null));
        model.addAttribute("eventos", resumenService.actividad(id));
        model.addAttribute("activo", "apiarios");
        return "apiario-detalle";
    }

    /**
     * Formulario vacío para crear un apiario.
     *
     * @param model modelo de la vista
     * @return la vista apiario-form.html
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("apiario", new Apiario());
        model.addAttribute("activo", "apiarios");
        return "apiario-form";
    }

    /**
     * Formulario con los datos de un apiario.
     *
     * @param id    id del apiario
     * @param model modelo de la vista
     * @return la vista apiario-form.html, o la lista si el apiario no existe
     */
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Apiario apiario = apiarioService.buscar(id);
        if (apiario == null) {
            return "redirect:/apiarios";
        }
        model.addAttribute("apiario", apiario);
        model.addAttribute("activo", "apiarios");
        return "apiario-form";
    }

    /**
     * Guarda el apiario. Si hay errores de validación vuelve al formulario y los muestra junto a cada campo.
     *
     * @param apiario   datos del formulario
     * @param resultado errores de validación (@Valid)
     * @param model     modelo de la vista
     * @param aviso     mensaje de éxito para la siguiente página
     * @return redirección a la lista, o el formulario con errores
     */
    @PostMapping("/guardar")
    public String guardar(@Valid Apiario apiario, BindingResult resultado, Model model, RedirectAttributes aviso) {
        if (resultado.hasErrors()) {
            model.addAttribute("activo", "apiarios");
            return "apiario-form";
        }
        apiarioService.guardar(apiario);
        aviso.addFlashAttribute("ok", "Apiario guardado.");
        return "redirect:/apiarios";
    }

    /**
     * Elimina un apiario sin colmenas ni usuarios.
     *
     * @param id    id del apiario
     * @param aviso mensaje de éxito o de error para la lista
     * @return redirección a la lista
     */
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes aviso) {
        try {
            apiarioService.eliminar(id);
            aviso.addFlashAttribute("ok", "Apiario eliminado.");
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/apiarios";
    }
}
