package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Apiario;

public interface IApiarioService {

    List<Apiario> listar();

    Apiario buscar(Integer id);

    void guardar(Apiario apiario);

    void eliminar(Integer id);
}
