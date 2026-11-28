package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Lote;

public interface ILoteService {

    List<Lote> listar();

    Lote buscar(Integer id);

    Lote buscarPorCodigo(String codigo);

    Lote crearDesdeCosecha(Integer cosechaId, Integer frascos, Integer gramosPorFrasco);
}
