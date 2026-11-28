package com.colmenapro.controller;

import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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

import com.colmenapro.domain.Cosecha;
import com.colmenapro.domain.Lote;
import com.colmenapro.service.ICosechaService;
import com.colmenapro.service.ILoteService;
import com.colmenapro.service.NegocioException;
import com.colmenapro.service.QrService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private ILoteService loteService;

    @Autowired
    private ICosechaService cosechaService;

    @Autowired
    private QrService qrService;

    @Value("${colmenapro.url-publica:}")
    private String urlPublica;

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("lotes", loteService.listar());
        model.addAttribute("sinLote", cosechaService.listarSinLote());
        model.addAttribute("activo", "lotes");
        return "lotes";
    }

    /**
     * Exporta a Excel (.xlsx) los lotes que el usuario puede ver. Usa Apache POI:
     * XSSFWorkbook es el libro, XSSFSheet la hoja y Row cada fila. El archivo se
     * escribe directo en la respuesta (HttpServletResponse) para que el navegador
     * lo descargue.
     */
    @GetMapping("/excel")
    public void exportarExcel(HttpServletResponse response) throws IOException {
        List<Lote> lotes = loteService.listar();

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=lotes_colmenapro.xlsx");

        try (XSSFWorkbook libro = new XSSFWorkbook()) {
            XSSFSheet hoja = libro.createSheet("Lotes");

            // Estilo en negrilla para los títulos
            CellStyle estiloTitulo = libro.createCellStyle();
            Font negrilla = libro.createFont();
            negrilla.setBold(true);
            estiloTitulo.setFont(negrilla);

            String[] titulos = { "Lote", "Fecha creación", "Cosecha", "Fecha cosecha", "Apiario", "Colmena",
                    "Tipo de miel", "Kg cosecha", "Frascos", "Gramos por frasco", "Kg envasados", "Estado" };
            Row filaTitulos = hoja.createRow(0);
            for (int i = 0; i < titulos.length; i++) {
                Cell celda = filaTitulos.createCell(i);
                celda.setCellValue(titulos[i]);
                celda.setCellStyle(estiloTitulo);
            }

            int numeroFila = 1;
            for (Lote l : lotes) {
                Cosecha c = l.getCosecha();
                Row fila = hoja.createRow(numeroFila++);
                fila.createCell(0).setCellValue(l.getCodigo());
                fila.createCell(1).setCellValue(l.getFechaCreacion() == null ? "" : l.getFechaCreacion().toString());
                fila.createCell(2).setCellValue(c.getCodigo());
                fila.createCell(3).setCellValue(c.getFecha().toString());
                fila.createCell(4).setCellValue(c.getApiario().getNombre());
                fila.createCell(5).setCellValue(c.getColmena().getCodigo());
                fila.createCell(6).setCellValue(c.getTipoMiel() == null ? "" : c.getTipoMiel());
                fila.createCell(7).setCellValue(c.getPesoKg().doubleValue());
                fila.createCell(8).setCellValue(l.getFrascos());
                fila.createCell(9).setCellValue(l.getGramosPorFrasco());
                fila.createCell(10).setCellValue(l.getFrascos() * l.getGramosPorFrasco() / 1000.0);
                fila.createCell(11).setCellValue(l.getEstado());
            }

            for (int i = 0; i < titulos.length; i++) {
                hoja.autoSizeColumn(i);
            }

            libro.write(response.getOutputStream());
        }
    }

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
