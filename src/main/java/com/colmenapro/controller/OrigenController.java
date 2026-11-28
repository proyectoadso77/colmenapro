package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.colmenapro.service.ILoteService;

/**
 * Página pública de origen de un lote (/origen/{codigo}). Es la que abre el
 * comprador al escanear el QR del frasco; no pide iniciar sesión.
 */
@Controller
public class OrigenController {

    @Autowired
    private ILoteService loteService;

    /**
     * @param codigo código del lote, por ejemplo M-2026-024
     * @param model  modelo de la vista
     * @return la vista origen.html (con un aviso si el lote no existe)
     */
    @GetMapping("/origen/{codigo}")
    public String origen(@PathVariable String codigo, Model model) {
        model.addAttribute("lote", loteService.buscarPorCodigo(codigo));
        return "origen";
    }
}
