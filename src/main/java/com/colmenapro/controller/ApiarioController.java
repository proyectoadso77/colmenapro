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

@Controller
@RequestMapping("/apiarios")
public class ApiarioController {

    @Autowired
    private IApiarioService apiarioService;

    @Autowired
    private IResumenService resumenService;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("l", resumenService.apiarios());
        model.addAttribute("activo", "apiarios");
        return "apiarios";
    }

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

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("apiario", new Apiario());
        model.addAttribute("activo", "apiarios");
        return "apiario-form";
    }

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
