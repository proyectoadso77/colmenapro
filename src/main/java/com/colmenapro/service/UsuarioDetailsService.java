package com.colmenapro.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.colmenapro.dao.UsuarioDao;
import com.colmenapro.domain.Usuario;

/**
 * Le dice a Spring Security cómo cargar un usuario desde la tabla usuario.
 * Patrón Builder: arma el usuario de Spring paso a paso con User.builder()
 * (username, password, roles, disabled) y lo termina con build().
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioDao usuarioDao;

    /**
     * Carga el usuario para el inicio de sesión. El rol sale del perfil (ADMIN o
     * APICULTOR) y un usuario con activo = false queda deshabilitado (no puede entrar).
     *
     * @param username nombre de usuario que se escribió en el login
     * @return los datos del usuario para Spring Security
     * @throws UsernameNotFoundException si no existe un usuario con ese nombre
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.builder()
                .username(u.getUsername())
                .password(u.getPassword())
                .roles(u.getPerfil().getNombre())
                .disabled(!Boolean.TRUE.equals(u.getActivo()))
                .build();
    }
}
