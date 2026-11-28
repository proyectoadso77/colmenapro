package com.colmenapro.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.colmenapro.domain.Lote;
import com.colmenapro.service.ExcelLotesService;
import com.colmenapro.service.ICosechaService;
import com.colmenapro.service.ILoteService;
import com.colmenapro.service.NegocioException;
import com.colmenapro.service.QrService;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Páginas de lotes (/lotes): lista, ficha, creación desde una cosecha, imagen del
 * código QR y descarga en Excel.
 */
@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private ILoteService loteService;

    @Autowired
    private ICosechaService cosechaService;

    @Autowired
    private QrService qrService;

    @Autowired
    private ExcelLotesService excelLotesService;

    @Value("${colmenapro.url-publica:}")
    private String urlPublica;

    /**
     * Lista de lotes y de cosechas que todavía no tienen lote.
     *
     * @param model modelo de la vista
     * @return la vista lotes.html
     */
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("lotes", loteService.listar());
        model.addAttribute("sinLote", cosechaService.listarSinLote());
        model.addAttribute("activo", "lotes");
        return "lotes";
    }

    /**
     * Exporta a Excel (.xlsx) los lotes que el usuario puede ver. El libro lo arma
     * ExcelLotesService con Apache POI y se escribe directo en la respuesta
     * (HttpServletResponse) para que el navegador lo descargue.
     */
    @GetMapping("/excel")
    public void exportarExcel(HttpServletResponse response) throws IOException {
        List<Lote> lotes = loteService.listar();   // respeta el apiario asignado al usuario

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + excelLotesService.nombreArchivo());

        excelLotesService.escribir(lotes, response.getOutputStream());
    }

    /**
     * Ficha de un lote con su código QR.
     *
     * @param id    id del lote
     * @param model modelo de la vista
     * @return la vista lote-detalle.html, o la lista si el lote no existe
     */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Lote lote = loteService.buscar(id);
        if (lote == null) {
            return "redirect:/lotes";
        }
        model.addAttribute("lote", lote);
        model.addAttribute("cosecha", lote.getCosecha());
        model.addAttribute("urlOrigen", urlOrigen(lote));
        model.addAttribute("activo", "lotes");
        return "lote-detalle";
    }

    /**
     * Crea el lote de una cosecha.
     *
     * @param cosechaId id de la cosecha
     * @param frascos   cuántos frascos se llenaron
     * @param gramos    gramos de miel en cada frasco
     * @param aviso     mensaje de éxito o de error
     * @return redirección a la ficha del lote creado, o a la lista si hubo un error
     */
    @PostMapping("/crear")
    public String crear(@RequestParam Integer cosechaId, @RequestParam Integer frascos,
            @RequestParam Integer gramos, RedirectAttributes aviso) {
        try {
            Lote lote = loteService.crearDesdeCosecha(cosechaId, frascos, gramos);
            aviso.addFlashAttribute("ok", "Lote " + lote.getCodigo() + " creado.");
            return "redirect:/lotes/" + lote.getId();
        } catch (NegocioException e) {
            aviso.addFlashAttribute("error", e.getMessage());
            return "redirect:/lotes";
        }
    }

    /**
     * Imagen PNG del código QR del lote. El QR lleva a la página pública de origen.
     *
     * @param id id del lote
     * @return los bytes de la imagen PNG
     * @throws ResponseStatusException 404 si el lote no existe
     */
    @GetMapping(value = "/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] qr(@PathVariable Integer id) {
        Lote lote = loteService.buscar(id);
        if (lote == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El lote no existe.");
        }
        return qrService.png(urlOrigen(lote), 360);
    }

    private String urlOrigen(Lote lote) {
        if (urlPublica != null && !urlPublica.isBlank()) {
            String base = urlPublica.endsWith("/") ? urlPublica.substring(0, urlPublica.length() - 1) : urlPublica;
            return base + "/origen/" + lote.getCodigo();
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path("/origen/{codigo}")
                .buildAndExpand(lote.getCodigo()).toUriString();
    }
}
