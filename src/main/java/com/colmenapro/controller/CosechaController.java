package com.colmenapro.controller;

import java.io.IOException;
import java.math.BigDecimal;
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
import com.colmenapro.domain.Cosecha;
import com.colmenapro.dto.FiltroCosecha;
import com.colmenapro.service.ExcelCosechasService;
import com.colmenapro.service.IColmenaService;
import com.colmenapro.service.ICosechaService;
import com.colmenapro.service.NegocioException;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 * Páginas de cosechas (/cosechas): lista con filtro multicriterio, registro y
 * descarga en Excel de lo que muestra el filtro.
 */
@Controller
@RequestMapping("/cosechas")
public class CosechaController {

    @Autowired
    private ICosechaService cosechaService;

    @Autowired
    private IColmenaService colmenaService;

    @Autowired
    private ExcelCosechasService excelCosechasService;

    /**
     * Lista de cosechas con el filtro multicriterio y tarjetas de resumen.
     *
     * @param filtro criterios del filtro (llegan por GET)
     * @param model  modelo de la vista
     * @return la vista cosechas.html
     */
    @GetMapping
    public String lista(@ModelAttribute("filtro") FiltroCosecha filtro, Model model) {
        // Las tarjetas de resumen se calculan con todas las cosechas del usuario;
        // la tabla muestra solo las que cumplen el filtro.
        List<Cosecha> cosechas = cosechaService.listar();
        LocalDate desde = LocalDate.now().minusDays(30);
        BigDecimal kilos30 = BigDecimal.ZERO;
        BigDecimal kilosSinLote = BigDecimal.ZERO;
        Cosecha ultimaSinLote = null;
        for (Cosecha c : cosechas) {
            if (!c.getFecha().isBefore(desde)) {
                kilos30 = kilos30.add(c.getPesoKg());
            }
            if (c.getLote() == null) {
                kilosSinLote = kilosSinLote.add(c.getPesoKg());
                if (ultimaSinLote == null) {
                    ultimaSinLote = c;
                }
            }
        }
        if (filtro.getDesde() != null && filtro.getHasta() != null && filtro.getDesde().isAfter(filtro.getHasta())) {
            model.addAttribute("error", "La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        List<Cosecha> filtradas = cosechaService.filtrar(filtro);
        BigDecimal kilosFiltro = filtradas.stream().map(Cosecha::getPesoKg).reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cosechas", filtradas);
        model.addAttribute("totalCosechas", cosechas.size());
        model.addAttribute("kilosFiltro", kilosFiltro);
        model.addAttribute("cantidadSinLote", cosechas.stream().filter(c -> c.getLote() == null).count());
        model.addAttribute("colmenasFiltro", colmenaService.listarTodas());
        model.addAttribute("tiposMiel", cosechas.stream().map(Cosecha::getTipoMiel)
                .filter(t -> t != null && !t.isBlank()).distinct().sorted().toList());
        model.addAttribute("kilos30", kilos30);
        model.addAttribute("kilosSinLote", kilosSinLote);
        model.addAttribute("ultimaSinLote", ultimaSinLote);
        model.addAttribute("activo", "cosechas");
        return "cosechas";
    }

    /**
     * Descarga en Excel exactamente las cosechas que muestra el filtro. Recibe los
     * mismos parámetros que la lista ({@code /cosechas?apiario=...&desde=...}).
     *
     * @param filtro   criterios del filtro multicriterio
     * @param response respuesta HTTP donde se escribe el archivo
     * @throws IOException si no se puede escribir el archivo
     */
    @GetMapping("/excel")
    public void exportarExcel(@ModelAttribute("filtro") FiltroCosecha filtro, HttpServletResponse response)
            throws IOException {
        List<Cosecha> cosechas = cosechaService.filtrar(filtro);   // respeta el apiario del usuario
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + excelCosechasService.nombreArchivo());
        excelCosechasService.escribir(cosechas, filtro, response.getOutputStream());
    }

    /**
     * Formulario para registrar una cosecha, con la fecha de hoy.
     *
     * @param colmena id de la colmena elegida de antemano (opcional)
     * @param model   modelo de la vista
     * @return la vista cosecha-form.html
     */
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Integer colmena, Model model) {
        Cosecha cosecha = new Cosecha();
        cosecha.setFecha(LocalDate.now());
        Colmena elegida = colmena == null ? null : colmenaService.buscar(colmena);
        cosecha.setColmena(elegida != null ? elegida : new Colmena());
        return formulario(cosecha, model);
    }

    /**
     * Registra la cosecha.
     *
     * @param cosecha   datos del formulario
     * @param resultado errores de validación (@Valid)
     * @param model     modelo de la vista
     * @param aviso     mensaje de éxito o de error para la lista
     * @return redirección a la lista de cosechas, o el formulario con errores
     */
    @PostMapping("/guardar")
    public String guardar(@Valid Cosecha cosecha, BindingResult resultado, Model model, RedirectAttributes aviso) {
        if (cosecha.getColmena() == null || cosecha.getColmena().getId() == null) {
            resultado.rejectValue("colmena", "requerido", "Selecciona la colmena de origen");
        }
        if (resultado.hasErrors()) {
            return formulario(cosecha, model);
        }
        try {
            cosechaService.guardar(cosecha);
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
            return "redirect:/cosechas";
        }
        aviso.addFlashAttribute("ok", "Cosecha registrada. El siguiente paso es crear su lote con QR.");
        return "redirect:/cosechas";
    }

    private String formulario(Cosecha cosecha, Model model) {
        model.addAttribute("cosecha", cosecha);
        model.addAttribute("colmenas", colmenaService.listarTodas());
        model.addAttribute("activo", "cosechas");
        return "cosecha-form";
    }
}
