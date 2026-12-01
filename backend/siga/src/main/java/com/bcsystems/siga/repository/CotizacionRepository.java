package com.bcsystems.siga.repository;

import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Cotizacion;
import com.bcsystems.siga.domain.en.EstadoCotizacion;

import java.util.List;

public interface CotizacionRepository extends SigaRepository<Cotizacion> {
    List<Cotizacion> findAllByOrderByFechaCreacionDesc();
    List<Cotizacion> findByEstadoOrderByFechaCreacionDesc(EstadoCotizacion estado);
    List<Cotizacion> findByClienteIdClienteOrderByFechaCreacionDesc(Integer idCliente);
}
