package com.colmenapro.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Revision;
import com.colmenapro.dto.FiltroRevision;
import com.colmenapro.service.IColmenaService;
import com.colmenapro.service.IRevisionService;
import com.colmenapro.service.NegocioException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/revisiones")
public class RevisionController {

    @Autowired
    private IRevisionService revisionService;

    @Autowired
    private IColmenaService colmenaService;

    @GetMapping
    public String lista(@ModelAttribute("filtro") FiltroRevision filtro, Model model) {
        if (filtro.getDesde() != null && filtro.getHasta() != null && filtro.getDesde().isAfter(filtro.getHasta())) {
            model.addAttribute("error", "La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        model.addAttribute("revisiones", revisionService.filtrar(filtro));
        model.addAttribute("colmenasFiltro", colmenaService.listarTodas());
        model.addAttribute("activo", "revisiones");
        return "revisiones";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Integer colmena, Model model) {
        Revision revision = new Revision();
        revision.setFecha(LocalDate.now());
        revision.setEstado("SANA");
        Colmena elegida = colmena == null ? null : colmenaService.buscar(colmena);
        revision.setColmena(elegida != null ? elegida : new Colmena());
        return formulario(revision, model);
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Revision revision, BindingResult resultado, Model model, RedirectAttributes aviso) {
        if (revision.getColmena() == null || revision.getColmena().getId() == null) {
            resultado.rejectValue("colmena", "requerido", "Selecciona la colmena");
        }
        if (resultado.hasErrors()) {
            return formulario(revision, model);
        }
        try {
            revisionService.registrar(revision);
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
            return "redirect:/revisiones";
        }
        aviso.addFlashAttribute("ok", "Revisión registrada.");
        return "redirect:/colmenas/" + revision.getColmena().getId();
    }

    private String formulario(Revision revision, Model model) {
        model.addAttribute("revision", revision);
        model.addAttribute("colmenas", colmenaService.listarTodas());
        model.addAttribute("activo", "revisiones");
        return "revision-form";
    }
}
