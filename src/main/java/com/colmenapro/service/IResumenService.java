package com.colmenapro.service;

import java.util.List;

public interface IResumenService {

    ResumenPanel panel(Integer apiarioId, Integer colmenaId);

    ListadoApiarios apiarios();

    List<Evento> actividad(Integer apiarioId);
}
