package com.colmenapro.service;

import java.util.List;

import com.colmenapro.domain.Revision;
import com.colmenapro.dto.FiltroRevision;

public interface IRevisionService {

    List<Revision> listarRecientes();

    List<Revision> filtrar(FiltroRevision filtro);

    List<Revision> listarPorColmena(Integer colmenaId);

    void registrar(Revision revision);
}
