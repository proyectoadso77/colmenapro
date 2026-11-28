package com.colmenapro.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.colmenapro.domain.Apiario;
import com.colmenapro.domain.Colmena;
import com.colmenapro.domain.Cosecha;
import com.colmenapro.service.Acceso;
import com.colmenapro.service.IApiarioService;
import com.colmenapro.service.IColmenaService;
import com.colmenapro.service.ICosechaService;
import com.colmenapro.service.IRevisionService;
import com.colmenapro.service.NegocioException;

import jakarta.validation.Valid;

/**
 * Páginas de colmenas (/colmenas): ficha, crear, editar y eliminar.
 */
@Controller
@RequestMapping("/colmenas")
public class ColmenaController {

    @Autowired
    private IColmenaService colmenaService;

    @Autowired
    private IApiarioService apiarioService;
    @Autowired
    private Acceso acceso;

    @Autowired
    private IRevisionService revisionService;

    @Autowired
    private ICosechaService cosechaService;

    /**
     * Ficha de una colmena: estado, revisiones y cosechas.
     *
     * @param id    id de la colmena
     * @param model modelo de la vista
     * @return la vista colmena-detalle.html, o la lista de apiarios si no existe
     */
    @GetMapping("/{id}")
    public String ficha(@PathVariable Integer id, Model model) {
        Colmena colmena = colmenaService.buscar(id);
        if (colmena == null) {
            return "redirect:/apiarios";
        }
        List<Cosecha> cosechas = cosechaService.listarPorColmena(id);
        LocalDate desde = LocalDate.now().minusDays(30);
        BigDecimal kilos30 = cosechas.stream().filter(c -> !c.getFecha().isBefore(desde)).map(Cosecha::getPesoKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("colmena", colmena);
        model.addAttribute("revisiones", revisionService.listarPorColmena(id));
        model.addAttribute("cosechas", cosechas);
        model.addAttribute("kilos30", kilos30);
        model.addAttribute("activo", "apiarios");
        return "colmena-detalle";
    }

    /**
     * Formulario para crear una colmena.
     *
     * @param apiario id del apiario elegido de antemano (opcional)
     * @param model   modelo de la vista
     * @return la vista colmena-form.html
     */
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Integer apiario, Model model) {
        Colmena colmena = new Colmena();
        if (apiario != null) {
            colmena.setApiario(apiarioService.buscar(apiario));
        }
        if (colmena.getApiario() == null) {
            Integer propio = acceso.apiarioAsignado();
            Apiario asignado = propio == null ? null : apiarioService.buscar(propio);
            colmena.setApiario(asignado != null ? asignado : new Apiario());
        }
        return formulario(colmena, model);
    }

    /**
     * Formulario con los datos de una colmena.
     *
     * @param id    id de la colmena
     * @param model modelo de la vista
     * @return la vista colmena-form.html, o la lista de apiarios si no existe
     */
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Colmena colmena = colmenaService.buscar(id);
        if (colmena == null) {
            return "redirect:/apiarios";
        }
        return formulario(colmena, model);
    }

    /**
     * Guarda la colmena. Revisa que el código no esté repetido en el apiario.
     *
     * @param colmena   datos del formulario
     * @param resultado errores de validación (@Valid)
     * @param model     modelo de la vista
     * @param aviso     mensaje de éxito para la ficha
     * @return redirección a la ficha de la colmena, o el formulario con errores
     */
    @PostMapping("/guardar")
    public String guardar(@Valid Colmena colmena, BindingResult resultado, Model model, RedirectAttributes aviso) {
        Integer apiarioId = colmena.getApiario() == null ? null : colmena.getApiario().getId();
        if (apiarioId == null) {
            resultado.rejectValue("apiario", "requerido", "Selecciona el apiario");
        } else if (colmena.getCodigo() != null && !colmena.getCodigo().isBlank()
                && colmenaService.existeCodigo(apiarioId, colmena.getCodigo().trim(), colmena.getId())) {
            resultado.rejectValue("codigo", "duplicado", "Ya existe una colmena con ese código en este apiario");
        }
        if (resultado.hasErrors()) {
            return formulario(colmena, model);
        }
        colmena.setCodigo(colmena.getCodigo().trim());
        colmena.setApiario(apiarioService.buscar(apiarioId));
        colmenaService.guardar(colmena);
        aviso.addFlashAttribute("ok", "Colmena guardada.");
        return "redirect:/colmenas/" + colmena.getId();
    }

    /**
     * Elimina una colmena sin revisiones ni cosechas.
     *
     * @param id    id de la colmena
     * @param aviso mensaje de éxito o de error
     * @return redirección al apiario (o a la ficha si no se pudo eliminar)
     */
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes aviso) {
        Colmena colmena = colmenaService.buscar(id);
        Integer apiarioId = colmena == null ? null : colmena.getApiario().getId();
        try {
            colmenaService.eliminar(id);
            aviso.addFlashAttribute("ok", "Colmena eliminada.");
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
            return "redirect:/colmenas/" + id;
        }
        return apiarioId == null ? "redirect:/apiarios" : "redirect:/apiarios/" + apiarioId;
    }

    private String formulario(Colmena colmena, Model model) {
        model.addAttribute("colmena", colmena);
        model.addAttribute("apiarios", apiarioService.listar());
        model.addAttribute("activo", "apiarios");
        return "colmena-form";
    }
}
