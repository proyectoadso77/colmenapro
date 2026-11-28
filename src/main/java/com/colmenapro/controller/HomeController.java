package com.colmenapro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.colmenapro.service.IResumenService;

@Controller
public class HomeController {

    @Autowired
    private IResumenService resumenService;

    @GetMapping("/")
    public String inicio() {
        return "inicio";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/panel")
    public String panel(@RequestParam(required = false) Integer apiario,
            @RequestParam(required = false) Integer colmena, Model model) {
        model.addAttribute("r", resumenService.panel(apiario, colmena));
        model.addAttribute("activo", "panel");
        return "panel";
    }
}
