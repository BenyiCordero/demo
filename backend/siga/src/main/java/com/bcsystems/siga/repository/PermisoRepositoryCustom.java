package com.bcsystems.siga.repository;

import java.util.List;

public interface PermisoRepositoryCustom {

    /** Módulos distintos, ordenados alfabéticamente. */
    List<String> findAllModulos();
}
