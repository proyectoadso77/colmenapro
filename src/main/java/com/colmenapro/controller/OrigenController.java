package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.colmenapro.service.ILoteService;

@Controller
public class OrigenController {

    @Autowired
    private ILoteService loteService;

    @GetMapping("/origen/{codigo}")
    public String origen(@PathVariable String codigo, Model model) {
        model.addAttribute("lote", loteService.buscarPorCodigo(codigo));
        return "origen";
    }
}
