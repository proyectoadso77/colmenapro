package com.colmenapro.service;

/**
 * Error de una regla de negocio (por ejemplo "el usuario ya existe" o "no se
 * puede eliminar un apiario con colmenas"). Los controladores la atrapan y
 * muestran el mensaje al usuario; si no la atrapan, la muestra
 * {@code ManejoErrores} en la página error/negocio.html.
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Campo del formulario al que se refiere el error, o null si es un error general. */
    private final String campo;

    /**
     * Crea un error general (no ligado a un campo del formulario).
     *
     * @param mensaje texto en español que verá el usuario
     */
    public NegocioException(String mensaje) {
        this(null, mensaje);
    }

    /**
     * Crea un error ligado a un campo, para mostrarlo junto a ese campo.
     *
     * @param campo   nombre del campo del formulario (por ejemplo "username")
     * @param mensaje texto en español que verá el usuario
     */
    public NegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    /**
     * @return el campo del formulario al que se refiere el error, o null si es general
     */
    public String getCampo() {
        return campo;
    }
}
