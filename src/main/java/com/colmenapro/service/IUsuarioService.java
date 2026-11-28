package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Perfil;
import com.colmenapro.domain.Usuario;
import com.colmenapro.dto.RegistroForm;
import com.colmenapro.dto.UsuarioForm;

/**
 * Administración de usuarios y perfiles (solo para el perfil ADMIN).
 * Los usuarios no se borran: se desactivan, y un usuario inactivo no puede
 * iniciar sesión.
 */
public interface IUsuarioService {

    /**
     * Lista todos los usuarios ordenados por nombre.
     *
     * @return los usuarios registrados
     * @throws org.springframework.security.access.AccessDeniedException si quien llama no es ADMIN
     */
    List<Usuario> listar();

    /**
     * Lista los perfiles de la tabla perfil, para el select del formulario.
     *
     * @return los perfiles ordenados por nombre
     */
    List<Perfil> listarPerfiles();

    /**
     * Arma el formulario de edición de un usuario, sin la contraseña.
     *
     * @param id id del usuario
     * @return los datos del usuario, o null si no existe
     */
    UsuarioForm formulario(Integer id);

    /**
     * Crea o actualiza un usuario. Revisa: usuario único, perfil válido, apiario
     * obligatorio para APICULTOR (y vacío para ADMIN), contraseña de mínimo 8
     * caracteres (obligatoria al crear; vacía al editar = se conserva), que el
     * admin no se quite a sí mismo el perfil ADMIN y que siempre quede al menos
     * un ADMIN activo. La contraseña se guarda cifrada con BCrypt.
     *
     * @param form datos del formulario
     * @return el usuario guardado
     * @throws NegocioException si no se cumple alguna regla (con el campo, si aplica)
     */
    Usuario guardar(UsuarioForm form);

    /**
     * Activa un usuario inactivo o desactiva uno activo. No se puede desactivar
     * al usuario con la sesión abierta ni al último ADMIN activo.
     *
     * @param id id del usuario
     * @return el usuario con su nuevo estado
     * @throws NegocioException si el cambio rompe una regla o el usuario no existe
     */
    Usuario cambiarEstado(Integer id);

    /**
     * Registro público: crea un usuario APICULTOR, sin apiario e inactivo
     * (activo = false). La contraseña se guarda cifrada con BCrypt. El
     * administrador lo activa después desde /usuarios. No exige sesión.
     *
     * @param form datos del formulario de registro (ya validados con @Valid)
     * @return el usuario creado
     * @throws NegocioException si el nombre de usuario ya existe (campo "username")
     */
    Usuario registrar(RegistroForm form);

    /**
     * Para la validación en vivo del registro: dice si un nombre de usuario
     * está libre (sin importar mayúsculas). No exige sesión.
     *
     * @param username nombre de usuario a revisar
     * @return true si nadie lo usa; false si ya existe o viene vacío
     */
    boolean usuarioDisponible(String username);
}
