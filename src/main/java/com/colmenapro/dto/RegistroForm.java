package com.colmenapro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos del formulario público de registro (/registro). La persona que se
 * registra queda como APICULTOR, sin apiario e inactiva, hasta que el
 * administrador la active desde /usuarios.
 * Las contraseñas nunca vuelven a la vista: si hay errores, se muestran vacías.
 */
@Getter
@Setter
public class RegistroForm {

    @NotBlank(message = "Escribe tu nombre")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "El nombre solo puede tener letras y espacios")
    private String nombre;

    @NotBlank(message = "Escribe un nombre de usuario")
    @Size(min = 4, max = 20, message = "El usuario debe tener entre 4 y 20 caracteres")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*\\d)[a-z][a-z0-9._]{3,19}$",
            message = "Empieza con una letra, incluye letras y números, y usa solo minúsculas, números, punto o guion bajo")
    private String username;

    /** BCrypt solo usa los primeros 72 bytes, por eso el máximo. */
    @NotBlank(message = "Escribe una contraseña")
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "La contraseña debe tener al menos una letra y un número")
    private String clave;

    @NotBlank(message = "Confirma tu contraseña")
    private String confirmarClave;
}
