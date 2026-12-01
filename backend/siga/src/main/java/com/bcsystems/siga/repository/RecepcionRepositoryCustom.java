package com.bcsystems.siga.repository;

import com.bcsystems.siga.domain.Recepcion;

import java.math.BigDecimal;
import java.util.List;

public interface RecepcionRepositoryCustom {

    /** Busca por folio o nombre de proveedor, opcionalmente en una sucursal. Más recientes primero. */
    List<Recepcion> buscar(String search, Integer idSucursal);

    BigDecimal sumTotalMetros();
}
