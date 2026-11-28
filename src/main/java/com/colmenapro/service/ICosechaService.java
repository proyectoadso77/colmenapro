package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Cosecha;
import com.colmenapro.dto.FiltroCosecha;

public interface ICosechaService {

    List<Cosecha> listar();

    List<Cosecha> filtrar(FiltroCosecha filtro);

    List<Cosecha> listarPorColmena(Integer colmenaId);

    List<Cosecha> listarSinLote();

    Cosecha buscar(Integer id);

    void guardar(Cosecha cosecha);
}
