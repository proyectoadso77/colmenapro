package com.colmenapro.controller;

import java.util.Iterator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.colmenapro.dao.LoteDao;
import com.colmenapro.domain.Lote;
import com.colmenapro.service.IResumenService;

/**
 * Páginas generales: inicio público, planes y precios, login y panel.
 */
@Controller
public class HomeController {

    @Autowired
    private LoteDao loteDao;

    @Autowired
    private IResumenService resumenService;

    /**
     * Página de inicio pública. Busca un lote de ejemplo para el botón "Ver un ejemplo real".
     *
     * @param model modelo de la vista
     * @return la vista inicio.html
     */
    @GetMapping("/")
    public String inicio(Model model) {
        // Primer lote registrado, para el botón "Ver un ejemplo real" (/origen/{codigo}).
        // Si no hay lotes, la vista oculta el botón.
        Iterator<Lote> lotes = loteDao.findAll().iterator();
        model.addAttribute("loteEjemplo", lotes.hasNext() ? lotes.next().getCodigo() : null);
        return "inicio";
    }

    /**
     * Página pública de planes y precios. Solo informativa: no aplica límites por plan.
     *
     * @return la vista precios.html
     */
    @GetMapping("/precios")
    public String precios() {
        return "precios";
    }

    /**
     * @return la vista login.html
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Panel del apiario: colmenas por estado, panal, kilos y alertas.
     *
     * @param apiario id del apiario a mostrar (opcional)
     * @param colmena id de la colmena seleccionada en el panal (opcional)
     * @param model   modelo de la vista
     * @return la vista panel.html
     */
    @GetMapping("/panel")
    public String panel(@RequestParam(required = false) Integer apiario,
            @RequestParam(required = false) Integer colmena, Model model) {
        model.addAttribute("r", resumenService.panel(apiario, colmena));
        model.addAttribute("activo", "panel");
        return "panel";
    }
}
