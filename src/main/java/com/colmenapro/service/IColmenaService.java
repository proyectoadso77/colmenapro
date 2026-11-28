package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Colmena;

public interface IColmenaService {

    List<Colmena> listarTodas();

    List<Colmena> listarPorApiario(Integer apiarioId);

    Colmena buscar(Integer id);

    boolean existeCodigo(Integer apiarioId, String codigo, Integer idActual);

    void guardar(Colmena colmena);

    void eliminar(Integer id);
}
