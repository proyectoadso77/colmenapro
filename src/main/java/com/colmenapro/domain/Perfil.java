package com.colmenapro.domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Perfil (rol) de un usuario. Se guarda en su propia tabla y cada usuario
 * queda relacionado con un perfil por la columna id_perfil.
 * Ejemplos: ADMIN (administrador) y APICULTOR.
 */
@Getter
@Setter
@Entity
@Table(name = "perfil")
public class Perfil implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Nombre del rol sin el prefijo ROLE_. Spring Security lo agrega solo. */
    @Column(nullable = false, unique = true)
    private String nombre;

    private String descripcion;
}
