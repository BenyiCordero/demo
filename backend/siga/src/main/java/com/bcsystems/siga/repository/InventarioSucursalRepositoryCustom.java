package com.bcsystems.siga.repository;

import com.bcsystems.siga.dto.InventarioSucursalProjection;

import java.util.Collection;
import java.util.List;

public interface InventarioSucursalRepositoryCustom {

    List<InventarioSucursalProjection> findProyeccionPorIds(Integer idSucursal, Collection<Integer> ids);

    /** Filas {nombre de sucursal, suma(costoPromedio * stock)}. */
    List<Object[]> sumCostoPorSucursal();
}
