package com.colmenapro.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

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
import com.colmenapro.service.ExcelRevisionesService;
import com.colmenapro.service.IColmenaService;
import com.colmenapro.service.IRevisionService;
import com.colmenapro.service.NegocioException;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Páginas de revisiones (/revisiones): lista con filtro multicriterio, registro y
 * descarga en Excel de lo que muestra el filtro.
 */
@Controller
@RequestMapping("/revisiones")
public class RevisionController {

    @Autowired
    private IRevisionService revisionService;

    @Autowired
    private IColmenaService colmenaService;

    @Autowired
    private ExcelRevisionesService excelRevisionesService;

    /**
     * Lista de revisiones con el filtro multicriterio.
     *
     * @param filtro criterios del filtro (llegan por GET)
     * @param model  modelo de la vista
     * @return la vista revisiones.html
     */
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

    /**
     * Descarga en Excel exactamente las revisiones que muestra el filtro. Recibe
     * los mismos parámetros que la lista ({@code /revisiones?estado=RIESGO&...}).
     *
     * @param filtro   criterios del filtro multicriterio
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si no se puede escribir el archivo
     */
    @GetMapping("/excel")
    public void exportarExcel(@ModelAttribute("filtro") FiltroRevision filtro, HttpServletResponse response)
            throws IOException {
        List<Revision> revisiones = revisionService.filtrar(filtro);   // respeta el apiario del usuario
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + excelRevisionesService.nombreArchivo());
        excelRevisionesService.escribir(revisiones, filtro, response.getOutputStream());
    }

    /**
     * Formulario para registrar una revisión, con la fecha de hoy y estado SANA.
     *
     * @param colmena id de la colmena elegida de antemano (opcional)
     * @param model   modelo de la vista
     * @return la vista revision-form.html
     */
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Integer colmena, Model model) {
        Revision revision = new Revision();
        revision.setFecha(LocalDate.now());
        revision.setEstado("SANA");
        Colmena elegida = colmena == null ? null : colmenaService.buscar(colmena);
        revision.setColmena(elegida != null ? elegida : new Colmena());
        return formulario(revision, model);
    }

    /**
     * Registra la revisión.
     *
     * @param revision  datos del formulario
     * @param resultado errores de validación (@Valid)
     * @param model     modelo de la vista
     * @param aviso     mensaje de éxito o de error
     * @return redirección a la ficha de la colmena, o el formulario con errores
     */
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
