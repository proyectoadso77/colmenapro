package com.colmenapro.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.colmenapro.service.NegocioException;

/**
 * Atrapa los errores que no se manejaron en cada controlador y muestra una
 * pantalla con un mensaje claro, en lugar de la página blanca de error de Spring.
 * Los errores de permiso (AccessDeniedException) no se atrapan aquí: esos los
 * maneja Spring Security y muestran error/403.html.
 */
@ControllerAdvice
public class ManejoErrores {

    /**
     * Muestra el mensaje de una regla de negocio que no atrapó el controlador.
     *
     * @param e     el error de negocio
     * @param model modelo de la vista
     * @return la vista error/negocio.html
     */
    @ExceptionHandler(NegocioException.class)
    public String negocio(NegocioException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error/negocio";
    }

    /**
     * Muestra un mensaje claro cuando la base de datos rechaza un dato repetido o relacionado.
     *
     * @param model modelo de la vista
     * @return la vista error/negocio.html
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String datosRepetidos(Model model) {
        model.addAttribute("mensaje",
                "No se pudo guardar porque el dato ya existe o está relacionado con otro registro. Intenta de nuevo.");
        return "error/negocio";
    }
}
