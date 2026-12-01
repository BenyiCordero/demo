package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.RecepcionDetalle;

import java.util.List;

public interface RecepcionDetalleRepository extends SigaRepository<RecepcionDetalle> {
    List<RecepcionDetalle> findByRecepcionIdRecepcion(Integer idRecepcion);

    List<RecepcionDetalle> findByRecepcionSucursalIdSucursal(Integer idSucursal);
}
