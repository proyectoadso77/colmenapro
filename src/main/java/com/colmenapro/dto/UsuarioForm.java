package com.colmenapro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos del formulario de usuarios (/usuarios/nuevo y /usuarios/editar/{id}).
 * Se usa en lugar de la entidad Usuario para que la contraseña cifrada (hash)
 * nunca llegue a la vista: el campo {@code clave} solo trae la contraseña nueva
 * que escribe el administrador, y siempre se muestra vacío.
 */
@Getter
@Setter
public class UsuarioForm {

    /** null al crear; el id del usuario al editar. */
    private Integer id;

    @NotBlank(message = "Escribe el nombre de la persona")
    @Size(max = 80, message = "El nombre puede tener hasta 80 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe el nombre de usuario")
    @Size(min = 3, max = 30, message = "El usuario debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = "Usa solo letras sin tildes, números, punto, guion o guion bajo")
    private String username;

    @NotNull(message = "Elige el perfil")
    private Integer perfilId;

    /** Obligatorio si el perfil es APICULTOR; se ignora si es ADMIN. */
    private Integer apiarioId;

    /** Contraseña nueva en texto plano. Obligatoria al crear; al editar, vacía = conservar la actual. */
    private String clave;

    /**
     * @return true si el formulario es para crear un usuario nuevo (id null)
     */
    public boolean isNuevo() {
        return id == null;
    }
}
