package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.VentaDetalle;

import java.util.List;

public interface VentaDetalleRepository extends SigaRepository<VentaDetalle>, VentaDetalleRepositoryCustom {
    List<VentaDetalle> findByVentaIdVenta(Integer idVenta);
}
